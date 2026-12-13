package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// Handles the JDBC connection to MySQL.
// The database and the tables are created only if they do not exist yet,
// so the data saved in earlier runs is kept.
public class DatabaseConnection {

    // Change these values here, or set the environment variables
    private static final String HOST = setting("CYBERTRACE_DB_HOST", "localhost");
    private static final String PORT = setting("CYBERTRACE_DB_PORT", "3306");
    private static final String DB_NAME = setting("CYBERTRACE_DB_NAME", "cybertrace");
    private static final String USER = setting("CYBERTRACE_DB_USER", "root");
    private static final String PASSWORD = setting("CYBERTRACE_DB_PASSWORD", "dbms");

    private static final String OPTIONS =
            "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private static boolean available = false;

    private static String setting(String name, String defaultValue) {

        String value = System.getenv(name);

        if (value == null) {
            return defaultValue;
        }

        return value;
    }

    // Creates the database and the tables if they are not there yet.
    // Returns false (and the program keeps running) if MySQL cannot be reached.
    public static boolean initialize() {

        try {
            createDatabase();
            createTables();
            available = true;

        } catch (SQLException e) {
            available = false;
            System.out.println("MySQL is not available: " + e.getMessage());
            System.out.println("CyberTrace will run without saving to the database.");
        }

        return available;
    }

    public static boolean isAvailable() {
        return available;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME + OPTIONS,
                USER, PASSWORD);
    }

    // Connects to the MySQL server (no database selected yet)
    private static void createDatabase() throws SQLException {

        try (Connection con = DriverManager.getConnection(
                "jdbc:mysql://" + HOST + ":" + PORT + "/" + OPTIONS,
                USER, PASSWORD);
             Statement st = con.createStatement()) {

            st.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + DB_NAME
                    + "` CHARACTER SET utf8mb4");
        }
    }

    private static void createTables() throws SQLException {

        try (Connection con = getConnection();
             Statement st = con.createStatement()) {

            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS cases ("
                    + " case_id VARCHAR(20) PRIMARY KEY,"
                    + " title VARCHAR(255) NOT NULL,"
                    + " description TEXT,"
                    + " category VARCHAR(100),"
                    + " status VARCHAR(30) NOT NULL,"
                    + " priority VARCHAR(20) NOT NULL,"
                    + " reporter_username VARCHAR(100) NOT NULL,"
                    + " investigator_username VARCHAR(100) NOT NULL)");

            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS suspects ("
                    + " suspect_id VARCHAR(20) PRIMARY KEY,"
                    + " name VARCHAR(255) NOT NULL,"
                    + " description TEXT,"
                    + " case_id VARCHAR(20) NOT NULL,"
                    + " status VARCHAR(30) NOT NULL,"
                    + " FOREIGN KEY (case_id) REFERENCES cases(case_id))");

            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS evidence ("
                    + " evidence_id VARCHAR(20) PRIMARY KEY,"
                    + " case_id VARCHAR(20) NOT NULL,"
                    + " evidence_type VARCHAR(100) NOT NULL,"
                    + " description TEXT,"
                    + " added_by VARCHAR(100) NOT NULL,"
                    + " FOREIGN KEY (case_id) REFERENCES cases(case_id))");
        }
    }
}
