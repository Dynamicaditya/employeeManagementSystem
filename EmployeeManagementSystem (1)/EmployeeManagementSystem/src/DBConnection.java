import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * DBConnection.java
 * Creates the JDBC connection to MySQL.
 * The URL, user name and password are read from config/db.properties,
 * so you never have to edit Java code to change them.
 */
public class DBConnection {

    private static final String CONFIG_FILE = "config/db.properties";

    // Reads the settings file and returns it as a Properties object
    public static Properties loadConfig() {
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(CONFIG_FILE)) {
            props.load(in);
        } catch (IOException e) {
            System.out.println("Could not read " + CONFIG_FILE + ". Run the program from the project's main folder.");
        }
        return props;
    }

    // Opens and returns a new connection to the database
    public static Connection getConnection() throws SQLException {
        Properties props = loadConfig();
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        try {
            // Step 1: Load the MySQL JDBC driver (comes from the jar file in the lib folder)
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL driver not found. Put the mysql-connector-j jar file inside the lib folder.");
        }

        // Step 2: Connect using URL + user + password
        return DriverManager.getConnection(url, user, password);
    }
}
