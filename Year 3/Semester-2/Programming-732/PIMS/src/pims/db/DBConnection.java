package pims.db;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Single point of access to the MySQL database.
 * Settings are read from db.properties (next to the program) when that file
 * exists, otherwise the defaults below are used. This lets a marker change the
 * MySQL password without recompiling the project.
 */
public final class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/pims_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static String url = DEFAULT_URL;
    private static String user = DEFAULT_USER;
    private static String password = DEFAULT_PASSWORD;

    static {
        loadSettings();
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            System.err.println("MySQL JDBC driver not found on the classpath. "
                    + "Add mysql-connector-j-<version>.jar to the classpath.");
        }
    }

    private DBConnection() {
    }

    private static void loadSettings() {
        File file = new File("db.properties");
        if (!file.exists()) {
            return;
        }
        try (InputStream in = new FileInputStream(file)) {
            Properties props = new Properties();
            props.load(in);
            url = props.getProperty("db.url", DEFAULT_URL);
            user = props.getProperty("db.user", DEFAULT_USER);
            password = props.getProperty("db.password", DEFAULT_PASSWORD);
        } catch (IOException ex) {
            System.err.println("Could not read db.properties, using defaults: " + ex.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** Used by the login screen to give a clear message when MySQL is not running. */
    public static boolean isReachable() {
        try (Connection c = getConnection()) {
            return c != null && !c.isClosed();
        } catch (SQLException ex) {
            return false;
        }
    }

    public static String describe() {
        return url;
    }
}
