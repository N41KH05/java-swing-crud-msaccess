package crud;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Provides a single shared JDBC connection to an MS Access .accdb file
 * using the UCanAccess driver (net.sf.ucanaccess).
 *
 * Download UCanAccess from:
 *   https://sourceforge.net/projects/ucanaccess/
 * or via Maven:
 *   net.sf.ucanaccess:ucanaccess:5.0.1
 *
 * Add ucanaccess-5.x.x.jar (and its dependencies) to your classpath.
 */
public class DatabaseConnection {

    // ── Change this path to wherever you want the .accdb file created/opened ──
    private static final String DB_PATH =
            System.getProperty("user.home") + "/company.accdb";

    private static final String JDBC_URL =
            "jdbc:ucanaccess://" + DB_PATH + ";newdatabaseversion=V2010";

    private static Connection connection = null;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("net.ucanaccess.jdbc.UcanaccessDriver");
            } catch (ClassNotFoundException e) {
                throw new SQLException(
                    "UCanAccess driver not found. " +
                    "Add ucanaccess-5.x.x.jar to your classpath.", e);
            }
            connection = DriverManager.getConnection(JDBC_URL);
            initSchema();
        }
        return connection;
    }

    /**
     * Creates the Department and Employee tables if they do not already exist.
     * Called automatically on first connection.
     */
    private static void initSchema() throws SQLException {
        try (Statement st = connection.createStatement()) {

            // Check and create Department
            try {
                st.executeQuery("SELECT id FROM Department WHERE 1=0");
            } catch (SQLException e) {
                st.execute(
                    "CREATE TABLE Department (" +
                    "  id       AUTOINCREMENT PRIMARY KEY, " +
                    "  title    TEXT(100) NOT NULL, " +
                    "  address  TEXT(200)" +
                    ")"
                );
                // Insert sample data
                st.execute("INSERT INTO Department (title, address) VALUES ('Engineering',     '123 Tech Avenue')");
                st.execute("INSERT INTO Department (title, address) VALUES ('Human Resources', '456 People Street')");
                st.execute("INSERT INTO Department (title, address) VALUES ('Marketing',       '789 Brand Blvd')");
                st.execute("INSERT INTO Department (title, address) VALUES ('Finance',         '321 Money Lane')");
            }

            // Check and create Employee
            try {
                st.executeQuery("SELECT employee_id FROM Employee WHERE 1=0");
            } catch (SQLException e) {
                st.execute(
                    "CREATE TABLE Employee (" +
                    "  employee_id   AUTOINCREMENT PRIMARY KEY, " +
                    "  name          TEXT(100) NOT NULL, " +
                    "  job           TEXT(100), " +
                    "  department_id INTEGER" +
                    ")"
                );
                // Insert sample data
                st.execute("INSERT INTO Employee (name, job, department_id) VALUES ('Alice Johnson',  'Software Engineer', 1)");
                st.execute("INSERT INTO Employee (name, job, department_id) VALUES ('Bob Smith',      'HR Manager',        2)");
                st.execute("INSERT INTO Employee (name, job, department_id) VALUES ('Carol Williams', 'Marketing Analyst', 3)");
                st.execute("INSERT INTO Employee (name, job, department_id) VALUES ('David Brown',    'Accountant',        4)");
                st.execute("INSERT INTO Employee (name, job, department_id) VALUES ('Eva Martinez',   'DevOps Engineer',   1)");
                st.execute("INSERT INTO Employee (name, job, department_id) VALUES ('Frank Wilson',   'Recruiter',         2)");
            }
        }
    }

    public static String getDbPath() { return DB_PATH; }

    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (SQLException ignored) {}
    }
}