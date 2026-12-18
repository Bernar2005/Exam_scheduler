package org.example.exam_schedule.dao;

import org.example.exam_schedule.config.DatabaseConfig;
import org.example.exam_schedule.model.ProgressSummary;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ProgressDao {
    private static final Logger LOGGER = Logger.getLogger(ProgressDao.class.getName());

    public void refreshProgressForUser(int userId) {
        String query = """
                SELECT s.subject_id, s.subject_name,
                       COUNT(se.session_id) AS total_sessions,
                       SUM(CASE WHEN se.status = 'completed' THEN 1 ELSE 0 END) AS completed_sessions
                FROM subjects s
                LEFT JOIN topics t ON t.subject_id = s.subject_id
                LEFT JOIN sessions se ON se.topic_id = t.topic_id
                WHERE s.user_id = ?
                GROUP BY s.subject_id, s.subject_name
                """;

        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement statement = connection.prepareStatement(query)) {
                    statement.setInt(1, userId);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        while (resultSet.next()) {
                            int subjectId = resultSet.getInt("subject_id");
                            int totalSessions = resultSet.getInt("total_sessions");
                            int completedSessions = resultSet.getInt("completed_sessions");
                            double percentage = totalSessions == 0 ? 0.0 : (completedSessions * 100.0 / totalSessions);
                            upsertProgress(connection, userId, subjectId, percentage);
                        }
                    }
                }
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error refreshing progress for user.", ex);
            throw new RuntimeException("Unable to refresh progress.", ex);
        }
    }

    public List<ProgressSummary> findByUserId(int userId) {
        String sql = """
                SELECT p.progress_id, p.user_id, p.subject_id, p.completion_percentage, s.subject_name,
                       COALESCE(stats.total_sessions, 0) AS total_sessions,
                       COALESCE(stats.completed_sessions, 0) AS completed_sessions
                FROM progress p
                INNER JOIN subjects s ON s.subject_id = p.subject_id
                LEFT JOIN (
                    SELECT s2.subject_id,
                           COUNT(se.session_id) AS total_sessions,
                           SUM(CASE WHEN se.status = 'completed' THEN 1 ELSE 0 END) AS completed_sessions
                    FROM subjects s2
                    LEFT JOIN topics t ON t.subject_id = s2.subject_id
                    LEFT JOIN sessions se ON se.topic_id = t.topic_id
                    WHERE s2.user_id = ?
                    GROUP BY s2.subject_id
                ) stats ON stats.subject_id = p.subject_id
                WHERE p.user_id = ?
                ORDER BY s.subject_name
                """;
        List<ProgressSummary> progressSummaries = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    ProgressSummary summary = new ProgressSummary();
                    summary.setProgressId(resultSet.getInt("progress_id"));
                    summary.setUserId(resultSet.getInt("user_id"));
                    summary.setSubjectId(resultSet.getInt("subject_id"));
                    summary.setSubjectName(resultSet.getString("subject_name"));
                    summary.setCompletionPercentage(resultSet.getDouble("completion_percentage"));
                    summary.setTotalSessions(resultSet.getInt("total_sessions"));
                    summary.setCompletedSessions(resultSet.getInt("completed_sessions"));
                    progressSummaries.add(summary);
                }
            }
            return progressSummaries;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error loading progress by user.", ex);
            throw new RuntimeException("Unable to load progress.", ex);
        }
    }

    private void upsertProgress(Connection connection, int userId, int subjectId, double percentage) throws SQLException {
        String mysqlSql = """
                INSERT INTO progress(user_id, subject_id, completion_percentage)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE completion_percentage = VALUES(completion_percentage)
                """;
        String postgresSql = """
                INSERT INTO progress(user_id, subject_id, completion_percentage)
                VALUES (?, ?, ?)
                ON CONFLICT (user_id, subject_id)
                DO UPDATE SET completion_percentage = EXCLUDED.completion_percentage
                """;
        String sql = "postgresql".equals(DatabaseConfig.getDialect()) ? postgresSql : mysqlSql;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, subjectId);
            statement.setDouble(3, percentage);
            statement.executeUpdate();
        }
    }
}
