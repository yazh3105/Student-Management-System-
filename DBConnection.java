package com.sms.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Central place to obtain JDBC connections.
 *
 * Credentials are read, in this order, from:
 *   1. a "db.properties" file in the working directory (git-ignored)
 *   2. environment variables DB_URL, DB_USER, DB_PASSWORD
 *   3. built-in defaults (localhost, root, empty password)
 */
public final class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/student_mgmt?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream("db.properties")) {
            props.load(in);
        } catch (IOException ignored) {
            // File is optional; fall back to environment variables / defaults.
        }
        URL = pick(props.getProperty("db.url"), System.getenv("DB_URL"), DEFAULT_URL);
        USER = pick(props.getProperty("db.user"), System.getenv("DB_USER"), "root");
        PASSWORD = pick(props.getProperty("db.password"), System.getenv("DB_PASSWORD"), "");
    }

    private DBConnection() {
    }

    private static String pick(String first, String second, String fallback) {
        if (first != null && !first.isBlank()) {
            return first.trim();
        }
        if (second != null && !second.isBlank()) {
            return second.trim();
        }
        return fallback;
    }

    /** Opens a new connection. Callers must close it (use try-with-resources). */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
