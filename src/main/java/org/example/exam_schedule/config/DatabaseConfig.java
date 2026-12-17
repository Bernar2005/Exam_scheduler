package org.example.exam_schedule.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class DatabaseConfig {
    private static final Logger LOGGER = Logger.getLogger(DatabaseConfig.class.getName());
    private static final Properties PROPERTIES = loadProperties();
    private static final String URL = requireEnvironment("DB_URL");
    private static final String USERNAME = requireEnvironment("DB_USERNAME");
    private static final String PASSWORD = requireEnvironment("DB_PASSWORD");
    private static final String DRIVER = requireNonBlank("db.driver", resolveProperty("db.driver", "DB_DRIVER"));
    private static final String DIALECT = resolveProperty("db.dialect", "DB_DIALECT", "mysql").trim().toLowerCase();

    static {
        try {
            Class.forName(DRIVER);
            LOGGER.info("Database driver loaded successfully.");
        } catch (ClassNotFoundException ex) {
            LOGGER.log(Level.SEVERE, "Unable to load JDBC driver.", ex);
            throw new IllegalStateException("Unable to load JDBC driver.", ex);
        }
    }

    private DatabaseConfig() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    public static String getDialect() {
        return DIALECT;
    }

    private static String resolveProperty(String propertyKey, String environmentKey) {
        return resolveProperty(propertyKey, environmentKey, null);
    }

    private static String resolveProperty(String propertyKey, String environmentKey, String fallback) {
        String systemValue = System.getProperty(propertyKey);
        if (isNotBlank(systemValue)) {
            return systemValue.trim();
        }

        String envValue = System.getenv(environmentKey);
        if (isNotBlank(envValue)) {
            return envValue.trim();
        }

        String fileValue = PROPERTIES.getProperty(propertyKey);
        if (isNotBlank(fileValue)) {
            return fileValue.trim();
        }

        return fallback;
    }

    private static String requireNonBlank(String key, String value) {
        if (!isNotBlank(value)) {
            throw new IllegalStateException(key + " is required.");
        }
        return value;
    }

    private static String requireEnvironment(String key) {
        return requireNonBlank(key, System.getenv(key));
    }

    private static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream inputStream = DatabaseConfig.class.getClassLoader().getResourceAsStream("database.properties")) {
            if (inputStream == null) {
                throw new IllegalStateException("database.properties not found on classpath.");
            }
            properties.load(inputStream);
            return properties;
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load database.properties.", ex);
        }
    }
}
