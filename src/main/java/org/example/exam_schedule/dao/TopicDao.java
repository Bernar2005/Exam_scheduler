package org.example.exam_schedule.dao;

import org.example.exam_schedule.config.DatabaseConfig;
import org.example.exam_schedule.model.Topic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TopicDao {
    private static final Logger LOGGER = Logger.getLogger(TopicDao.class.getName());

    public List<Topic> findByUserId(int userId) {
        String sql = """
                SELECT t.topic_id, t.subject_id, t.topic_name, t.estimated_time, s.subject_name
                FROM topics t
                INNER JOIN subjects s ON s.subject_id = t.subject_id
                WHERE s.user_id = ?
                ORDER BY s.subject_name, t.topic_name
                """;
        List<Topic> topics = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    topics.add(mapRow(resultSet));
                }
            }
            return topics;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error loading topics.", ex);
            throw new RuntimeException("Unable to load topics.", ex);
        }
    }

    public List<Topic> findBySubjectIdAndUserId(int subjectId, int userId) {
        String sql = """
                SELECT t.topic_id, t.subject_id, t.topic_name, t.estimated_time, s.subject_name
                FROM topics t
                INNER JOIN subjects s ON s.subject_id = t.subject_id
                WHERE t.subject_id = ? AND s.user_id = ?
                ORDER BY t.topic_name
                """;
        List<Topic> topics = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, subjectId);
            statement.setInt(2, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    topics.add(mapRow(resultSet));
                }
            }
            return topics;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error loading subject topics.", ex);
            throw new RuntimeException("Unable to load topics.", ex);
        }
    }

    public Optional<Topic> findByIdAndUserId(int topicId, int userId) {
        String sql = """
                SELECT t.topic_id, t.subject_id, t.topic_name, t.estimated_time, s.subject_name
                FROM topics t
                INNER JOIN subjects s ON s.subject_id = t.subject_id
                WHERE t.topic_id = ? AND s.user_id = ?
                """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, topicId);
            statement.setInt(2, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error loading topic by id.", ex);
            throw new RuntimeException("Unable to load topic.", ex);
        }
    }

    public int create(Topic topic, int userId) {
        String sql = """
                INSERT INTO topics(subject_id, topic_name, estimated_time)
                SELECT ?, ?, ?
                WHERE EXISTS(SELECT 1 FROM subjects WHERE subject_id = ? AND user_id = ?)
                """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, topic.getSubjectId());
            statement.setString(2, topic.getTopicName());
            statement.setInt(3, topic.getEstimatedTime());
            statement.setInt(4, topic.getSubjectId());
            statement.setInt(5, userId);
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
            LOGGER.log(Level.SEVERE, "Error creating topic.", ex);
            throw new RuntimeException("Unable to create topic.", ex);
        }
    }

    public boolean update(Topic topic, int userId) {
        String sql = """
                UPDATE topics t
                INNER JOIN subjects s ON s.subject_id = t.subject_id
                SET t.subject_id = ?, t.topic_name = ?, t.estimated_time = ?
                WHERE t.topic_id = ? AND s.user_id = ?
                """;
        if ("postgresql".equals(DatabaseConfig.getDialect())) {
            sql = """
                    UPDATE topics t
                    SET subject_id = ?, topic_name = ?, estimated_time = ?
                    WHERE topic_id = ?
                    AND EXISTS (
                        SELECT 1 FROM subjects s
                        WHERE s.subject_id = t.subject_id AND s.user_id = ?
                    )
                    """;
        }

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, topic.getSubjectId());
            statement.setString(2, topic.getTopicName());
            statement.setInt(3, topic.getEstimatedTime());
            statement.setInt(4, topic.getTopicId());
            statement.setInt(5, userId);
            return statement.executeUpdate() > 0;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error updating topic.", ex);
            throw new RuntimeException("Unable to update topic.", ex);
        }
    }

    public boolean delete(int topicId, int userId) {
        String sql = """
                DELETE t FROM topics t
                INNER JOIN subjects s ON s.subject_id = t.subject_id
                WHERE t.topic_id = ? AND s.user_id = ?
                """;
        if ("postgresql".equals(DatabaseConfig.getDialect())) {
            sql = """
                    DELETE FROM topics t
                    WHERE t.topic_id = ?
                    AND EXISTS (
                        SELECT 1 FROM subjects s
                        WHERE s.subject_id = t.subject_id AND s.user_id = ?
                    )
                    """;
        }
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, topicId);
            statement.setInt(2, userId);
            return statement.executeUpdate() > 0;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error deleting topic.", ex);
            throw new RuntimeException("Unable to delete topic.", ex);
        }
    }

    public int countByUserId(int userId) {
        String sql = """
                SELECT COUNT(*)
                FROM topics t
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
            LOGGER.log(Level.SEVERE, "Error counting topics.", ex);
            throw new RuntimeException("Unable to count topics.", ex);
        }
    }

    private Topic mapRow(ResultSet resultSet) throws SQLException {
        Topic topic = new Topic();
        topic.setTopicId(resultSet.getInt("topic_id"));
        topic.setSubjectId(resultSet.getInt("subject_id"));
        topic.setTopicName(resultSet.getString("topic_name"));
        topic.setEstimatedTime(resultSet.getInt("estimated_time"));
        topic.setSubjectName(resultSet.getString("subject_name"));
        return topic;
    }
}
