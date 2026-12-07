import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;
import java.sql.Connection;
import java.util.Properties;

/**
 * Main.java  -  START HERE.
 * Starts a tiny web server that is built into Java (com.sun.net.httpserver).
 * No Tomcat, no Servlets, no JSP, no framework needed.
 *
 * The server does two things:
 *   1. Shows the HTML pages from the "web" folder       (StaticFileHandler)
 *   2. Answers /api/... requests using Java + JDBC      (ApiHandler)
 */
public class Main {

    public static void main(String[] args) throws Exception {

        Properties config = DBConnection.loadConfig();
        int port = Integer.parseInt(config.getProperty("server.port", "8080"));

        // Check the database connection first, so problems are shown clearly at start-up
        try (Connection con = DBConnection.getConnection()) {
            System.out.println("[OK] Connected to MySQL database.");
        } catch (Exception e) {
            System.out.println("[ERROR] Could not connect to MySQL: " + e.getMessage());
            System.out.println("        Check config/db.properties, and make sure MySQL is running.");
            return;
        }

        // Create the server and register the two handlers
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/", new ApiHandler());      // Java + JDBC part
        server.createContext("/", new StaticFileHandler());   // HTML / CSS / JS files
        server.start();

        System.out.println("[OK] Server started.");
        System.out.println("     Open your browser and go to:  http://localhost:" + port);
        System.out.println("     Press Ctrl + C to stop the server.");
    }
}
