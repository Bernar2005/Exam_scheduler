package org.example.exam_schedule.dao;

import org.example.exam_schedule.config.DatabaseConfig;
import org.example.exam_schedule.model.StudySession;
import org.example.exam_schedule.model.WeakTopic;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SessionDao {
    private static final Logger LOGGER = Logger.getLogger(SessionDao.class.getName());

    public int create(StudySession session, int userId) {
        String sql = """
                INSERT INTO sessions(topic_id, scheduled_date, scheduled_time, duration, status)
                SELECT ?, ?, ?, ?, ?
                WHERE EXISTS (
                    SELECT 1
                    FROM topics t
                    INNER JOIN subjects s ON s.subject_id = t.subject_id
                    WHERE t.topic_id = ? AND s.user_id = ?
                )
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, session.getTopicId());
            statement.setDate(2, Date.valueOf(session.getScheduledDate()));
            statement.setTime(3, Time.valueOf(session.getScheduledTime()));
            statement.setInt(4, session.getDuration());
            statement.setString(5, session.getStatus());
            statement.setInt(6, session.getTopicId());
            statement.setInt(7, userId);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                return 0;
            }
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
            return 0;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error creating session.", ex);
            throw new RuntimeException("Unable to create session.", ex);
        }
    }

    public boolean update(StudySession session, int userId) {
        String sql = """
                UPDATE sessions se
                SET topic_id = ?, scheduled_date = ?, scheduled_time = ?, duration = ?, status = ?
                WHERE se.session_id = ?
                AND EXISTS (
                    SELECT 1 FROM topics t
                    INNER JOIN subjects s ON s.subject_id = t.subject_id
                    WHERE t.topic_id = se.topic_id AND s.user_id = ?
                )
                AND EXISTS (
                    SELECT 1 FROM topics t2
                    INNER JOIN subjects s2 ON s2.subject_id = t2.subject_id
                    WHERE t2.topic_id = ? AND s2.user_id = ?
                )
                """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, session.getTopicId());
            statement.setDate(2, Date.valueOf(session.getScheduledDate()));
            statement.setTime(3, Time.valueOf(session.getScheduledTime()));
            statement.setInt(4, session.getDuration());
            statement.setString(5, session.getStatus());
            statement.setInt(6, session.getSessionId());
            statement.setInt(7, userId);
            statement.setInt(8, session.getTopicId());
            statement.setInt(9, userId);
            return statement.executeUpdate() > 0;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error updating session.", ex);
            throw new RuntimeException("Unable to update session.", ex);
        }
    }

    public boolean delete(int sessionId, int userId) {
        String sql = """
                DELETE FROM sessions
                WHERE session_id = ?
                AND EXISTS (
                    SELECT 1
                    FROM topics t
                    INNER JOIN subjects s ON s.subject_id = t.subject_id
                    WHERE t.topic_id = sessions.topic_id AND s.user_id = ?
                )
                """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, sessionId);
            statement.setInt(2, userId);
            return statement.executeUpdate() > 0;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error deleting session.", ex);
            throw new RuntimeException("Unable to delete session.", ex);
        }
    }

    public boolean markCompleted(int sessionId, int userId) {
        String sql = """
                UPDATE sessions
                SET status = 'completed'
                WHERE session_id = ?
                AND EXISTS (
                    SELECT 1
                    FROM topics t
                    INNER JOIN subjects s ON s.subject_id = t.subject_id
                    WHERE t.topic_id = sessions.topic_id AND s.user_id = ?
                )
                """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, sessionId);
            statement.setInt(2, userId);
            return statement.executeUpdate() > 0;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error marking session as completed.", ex);
            throw new RuntimeException("Unable to update session status.", ex);
        }
    }

    public Optional<StudySession> findByIdAndUserId(int sessionId, int userId) {
        String sql = baseSessionQuery() + " WHERE se.session_id = ? AND s.user_id = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, sessionId);
            statement.setInt(2, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapSession(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error finding session by id.", ex);
            throw new RuntimeException("Unable to load session.", ex);
        }
    }

    public List<StudySession> findByUserId(int userId) {
        String sql = baseSessionQuery() + " WHERE s.user_id = ? ORDER BY se.scheduled_date, se.scheduled_time";
        List<StudySession> sessions = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    sessions.add(mapSession(resultSet));
                }
            }
            return sessions;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error finding sessions by user id.", ex);
            throw new RuntimeException("Unable to load sessions.", ex);
        }
    }

    public List<StudySession> findUpcomingByUserId(int userId, int limit) {
        String sql = baseSessionQuery() + """
                 WHERE s.user_id = ? AND se.scheduled_date >= ? AND se.status = 'planned'
                 ORDER BY se.scheduled_date, se.scheduled_time
                 LIMIT ?
                """;
        List<StudySession> sessions = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setDate(2, Date.valueOf(LocalDate.now()));
            statement.setInt(3, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    sessions.add(mapSession(resultSet));
                }
            }
            return sessions;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error loading upcoming sessions.", ex);
            throw new RuntimeException("Unable to load upcoming sessions.", ex);
        }
    }

    public List<StudySession> findByDateRange(int userId, LocalDate startDate, LocalDate endDate) {
        String sql = baseSessionQuery() + """
                 WHERE s.user_id = ? AND se.scheduled_date BETWEEN ? AND ?
                 ORDER BY se.scheduled_date, se.scheduled_time
                """;
        List<StudySession> sessions = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setDate(2, Date.valueOf(startDate));
            statement.setDate(3, Date.valueOf(endDate));
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    sessions.add(mapSession(resultSet));
                }
            }
            return sessions;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error loading sessions by date range.", ex);
            throw new RuntimeException("Unable to load sessions.", ex);
        }
    }

    public List<WeakTopic> findWeakTopics(int userId, int thresholdPercent, int limit) {
        String sql = """
                SELECT t.topic_id, t.topic_name, s.subject_name,
                       SUM(CASE WHEN se.status = 'completed' THEN 1 ELSE 0 END) AS completed_sessions,
                       COUNT(se.session_id) AS total_sessions
                FROM topics t
                INNER JOIN subjects s ON s.subject_id = t.subject_id
                LEFT JOIN sessions se ON se.topic_id = t.topic_id
                WHERE s.user_id = ?
                GROUP BY t.topic_id, t.topic_name, s.subject_name
                HAVING COUNT(se.session_id) > 0
                   AND (SUM(CASE WHEN se.status = 'completed' THEN 1 ELSE 0 END) * 100.0 / COUNT(se.session_id)) < ?
                ORDER BY (SUM(CASE WHEN se.status = 'completed' THEN 1 ELSE 0 END) * 100.0 / COUNT(se.session_id)) ASC,
                         COUNT(se.session_id) DESC
                LIMIT ?
                """;
        List<WeakTopic> weakTopics = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, thresholdPercent);
            statement.setInt(3, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    WeakTopic weakTopic = new WeakTopic();
                    weakTopic.setTopicId(resultSet.getInt("topic_id"));
                    weakTopic.setTopicName(resultSet.getString("topic_name"));
                    weakTopic.setSubjectName(resultSet.getString("subject_name"));
                    int completed = resultSet.getInt("completed_sessions");
                    int total = resultSet.getInt("total_sessions");
                    weakTopic.setCompletedSessions(completed);
                    weakTopic.setTotalSessions(total);
                    weakTopic.setCompletionPercentage(total == 0 ? 0.0 : (completed * 100.0 / total));
                    weakTopics.add(weakTopic);
                }
            }
            return weakTopics;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error loading weak topics.", ex);
            throw new RuntimeException("Unable to load weak topics.", ex);
        }
    }

    public List<LocalDate> findCompletedSessionDatesDesc(int userId) {
        String sql = """
                SELECT DISTINCT se.scheduled_date
                FROM sessions se
                INNER JOIN topics t ON t.topic_id = se.topic_id
                INNER JOIN subjects s ON s.subject_id = t.subject_id
                WHERE s.user_id = ? AND se.status = 'completed'
                ORDER BY se.scheduled_date DESC
                """;
        List<LocalDate> dates = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    dates.add(resultSet.getDate("scheduled_date").toLocalDate());
                }
            }
            return dates;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error loading completed session dates.", ex);
            throw new RuntimeException("Unable to load streak data.", ex);
        }
    }

    public int findCompletedMinutesBetween(int userId, LocalDate startDate, LocalDate endDate) {
        String sql = """
                SELECT COALESCE(SUM(se.duration), 0) AS total_minutes
                FROM sessions se
                INNER JOIN topics t ON t.topic_id = se.topic_id
                INNER JOIN subjects s ON s.subject_id = t.subject_id
                WHERE s.user_id = ?
                  AND se.status = 'completed'
                  AND se.scheduled_date BETWEEN ? AND ?
                """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setDate(2, Date.valueOf(startDate));
            statement.setDate(3, Date.valueOf(endDate));
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt("total_minutes");
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error summing completed minutes.", ex);
            throw new RuntimeException("Unable to load study summary.", ex);
        }
    }

    public int countByUserId(int userId) {
        String sql = """
                SELECT COUNT(*)
                FROM sessions se
                INNER JOIN topics t ON t.topic_id = se.topic_id
                INNER JOIN subjects s ON s.subject_id = t.subject_id
                WHERE s.user_id = ?
                """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error counting sessions.", ex);
            throw new RuntimeException("Unable to count sessions.", ex);
        }
    }

    private String baseSessionQuery() {
        return """
                SELECT se.session_id, se.topic_id, se.scheduled_date, se.scheduled_time, se.duration, se.status,
                       t.topic_name, s.subject_id, s.subject_name
                FROM sessions se
                INNER JOIN topics t ON t.topic_id = se.topic_id
                INNER JOIN subjects s ON s.subject_id = t.subject_id
                """;
    }

    private StudySession mapSession(ResultSet resultSet) throws SQLException {
        StudySession session = new StudySession();
        session.setSessionId(resultSet.getInt("session_id"));
        session.setTopicId(resultSet.getInt("topic_id"));
        session.setTopicName(resultSet.getString("topic_name"));
        session.setSubjectId(resultSet.getInt("subject_id"));
        session.setSubjectName(resultSet.getString("subject_name"));
        session.setScheduledDate(resultSet.getDate("scheduled_date").toLocalDate());
        session.setScheduledTime(resultSet.getTime("scheduled_time").toLocalTime());
        session.setDuration(resultSet.getInt("duration"));
        session.setStatus(resultSet.getString("status"));
        return session;
    }
}
