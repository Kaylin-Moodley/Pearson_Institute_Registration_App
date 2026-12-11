/*
 * Filename: ConnectionImplement.java
 * Author: Kaylin Moodley
 * Description: Server-side implementation of ConnectInterface. Handles JDBC
 *              connection management, input validation, and parameterized SQL
 *              insertion into the MySQL 'registrants' database.
 */

import java.rmi.RemoteException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ConnectionImplement implements ConnectInterface {

    // Database configuration with environment variable overrides and local defaults
    private static final String DB_URL = System.getenv().getOrDefault(
            "PIHE_DB_URL", "jdbc:mysql://localhost:3306/registrants?useSSL=false&serverTimezone=UTC");
    private static final String DB_USER = System.getenv().getOrDefault("PIHE_DB_USER", "root");
    private static final String DB_PASSWORD = System.getenv().getOrDefault("PIHE_DB_PASSWORD", "");

    private static final String INSERT_STUDENT_SQL =
            "INSERT INTO students (idnumber, name, surname, age, cellnumber, degree) VALUES (?, ?, ?, ?, ?, ?)";

    @Override
    public void insert(int id, String name, String surname, int age, int cellNum, String degree) throws RemoteException {
        // Server-side validation to guard against invalid remote calls
        if (name == null || name.isBlank() || surname == null || surname.isBlank() || degree == null || degree.isBlank()) {
            throw new RemoteException("Validation error: Name, surname, and degree are required.");
        }
        if (age < 16 || age > 120) {
            throw new RemoteException("Validation error: Age must be between 16 and 120.");
        }

        // Try-with-resources ensures Connection and PreparedStatement close automatically
        try (
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            PreparedStatement ps = conn.prepareStatement(INSERT_STUDENT_SQL)
        ) {
            ps.setInt(1, id);
            ps.setString(2, name.trim());
            ps.setString(3, surname.trim());
            ps.setInt(4, age);
            ps.setInt(5, cellNum);
            ps.setString(6, degree.trim());

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0) {
                throw new RemoteException("Database error: No student record was inserted.");
            }

            System.out.printf("Registered student -> ID: %d | %s %s | Degree: %s%n",
                    id, name.trim(), surname.trim(), degree.trim());

        } catch (SQLException e) {
            System.err.println("Database error during registration: " + e.getMessage());
            throw new RemoteException("Database error: Could not save student registration.", e);
        }
    }
}
