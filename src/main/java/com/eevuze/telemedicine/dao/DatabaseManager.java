package com.eevuze.telemedicine.dao;

import com.eevuze.telemedicine.util.PasswordUtil;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseManager {
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/E-evuze-java?sslmode=disable";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "urban";

    private DatabaseManager() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            // Ensures DriverManager can find the PostgreSQL driver.
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "PostgreSQL JDBC driver not found in classpath. Make sure you run using Maven dependencies.",
                e
            );
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public static void initializeSchema() {
        String createUsers = """
            CREATE TABLE IF NOT EXISTS users (
                id SERIAL PRIMARY KEY,
                username VARCHAR(100) UNIQUE NOT NULL,
                password_hash VARCHAR(255) NOT NULL,
                role VARCHAR(20) NOT NULL,
                full_name VARCHAR(150) NOT NULL,
                specialization VARCHAR(150)
            );
            """;
        String createAppointments = """
            CREATE TABLE IF NOT EXISTS appointments (
                id SERIAL PRIMARY KEY,
                doctor_id INTEGER NOT NULL,
                patient_id INTEGER NOT NULL,
                scheduled_at TIMESTAMP NOT NULL,
                status VARCHAR(30) NOT NULL,
                notes TEXT,
                FOREIGN KEY (doctor_id) REFERENCES users(id),
                FOREIGN KEY (patient_id) REFERENCES users(id)
            );
            """;
        String createRecords = """
            CREATE TABLE IF NOT EXISTS medical_records (
                id SERIAL PRIMARY KEY,
                patient_id INTEGER NOT NULL,
                doctor_id INTEGER NOT NULL,
                diagnosis TEXT NOT NULL,
                prescription TEXT,
                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (doctor_id) REFERENCES users(id),
                FOREIGN KEY (patient_id) REFERENCES users(id)
            );
            """;
        String createMessages = """
            CREATE TABLE IF NOT EXISTS consultation_messages (
                id SERIAL PRIMARY KEY,
                sender_username VARCHAR(100) NOT NULL,
                receiver_username VARCHAR(100) NOT NULL,
                message_text TEXT NOT NULL,
                sent_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
            );
            """;

        try (Connection connection = getConnection(); Statement stmt = connection.createStatement()) {
            stmt.execute(createUsers);
            stmt.execute(createAppointments);
            stmt.execute(createRecords);
            stmt.execute(createMessages);
            seedData(stmt);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize database schema.", e);
        }
    }

    private static void seedData(Statement stmt) throws SQLException {
        stmt.execute("""
            INSERT INTO users (id, username, password_hash, role, full_name, specialization)
            VALUES (1, 'doctor1', '%s', 'DOCTOR', 'Dr. Alice Ncube', 'General Medicine')
            ON CONFLICT (id) DO NOTHING;
            """.formatted(PasswordUtil.sha256("doctor123")));

        stmt.execute("""
            INSERT INTO users (id, username, password_hash, role, full_name, specialization)
            VALUES (2, 'patient1', '%s', 'PATIENT', 'John Dube', NULL)
            ON CONFLICT (id) DO NOTHING;
            """.formatted(PasswordUtil.sha256("patient123")));
    }
}
