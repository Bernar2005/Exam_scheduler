package org.example.exam_schedule.dao;

import org.example.exam_schedule.config.DatabaseConfig;
import org.example.exam_schedule.model.Subject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SubjectDao {
    private static final Logger LOGGER = Logger.getLogger(SubjectDao.class.getName());

    public List<Subject> findByUserId(int userId) {
        String sql = "SELECT subject_id, user_id, subject_name FROM subjects WHERE user_id = ? ORDER BY subject_name";
        List<Subject> subjects = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    subjects.add(mapRow(resultSet));
                }
            }
            return subjects;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error finding subjects by user id.", ex);
            throw new RuntimeException("Unable to load subjects.", ex);
        }
    }

    public Optional<Subject> findByIdAndUserId(int subjectId, int userId) {
        String sql = "SELECT subject_id, user_id, subject_name FROM subjects WHERE subject_id = ? AND user_id = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, subjectId);
            statement.setInt(2, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error finding subject by id and user id.", ex);
            throw new RuntimeException("Unable to load subject.", ex);
        }
    }

    public int create(Subject subject) {
        String sql = "INSERT INTO subjects(user_id, subject_name) VALUES (?, ?)";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, subject.getUserId());
            statement.setString(2, subject.getSubjectName());
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
            return 0;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error creating subject.", ex);
            throw new RuntimeException("Unable to create subject.", ex);
        }
    }

    public boolean update(Subject subject) {
        String sql = "UPDATE subjects SET subject_name = ? WHERE subject_id = ? AND user_id = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, subject.getSubjectName());
            statement.setInt(2, subject.getSubjectId());
            statement.setInt(3, subject.getUserId());
            return statement.executeUpdate() > 0;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error updating subject.", ex);
            throw new RuntimeException("Unable to update subject.", ex);
        }
    }

    public boolean delete(int subjectId, int userId) {
        String sql = "DELETE FROM subjects WHERE subject_id = ? AND user_id = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, subjectId);
            statement.setInt(2, userId);
            return statement.executeUpdate() > 0;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error deleting subject.", ex);
            throw new RuntimeException("Unable to delete subject.", ex);
        }
    }

    public int countByUserId(int userId) {
        String sql = "SELECT COUNT(*) FROM subjects WHERE user_id = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error counting subjects.", ex);
            throw new RuntimeException("Unable to count subjects.", ex);
        }
    }

    private Subject mapRow(ResultSet resultSet) throws SQLException {
        Subject subject = new Subject();
        subject.setSubjectId(resultSet.getInt("subject_id"));
        subject.setUserId(resultSet.getInt("user_id"));
        subject.setSubjectName(resultSet.getString("subject_name"));
        return subject;
    }
}
