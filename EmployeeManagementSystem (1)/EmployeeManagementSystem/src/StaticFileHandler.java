import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * StaticFileHandler.java
 * Sends the HTML, CSS and JavaScript files from the "web" folder to the browser.
 * Example: http://localhost:8080/view.html  ->  web/view.html
 */
public class StaticFileHandler implements HttpHandler {

    private static final Path WEB_FOLDER = Paths.get("web").toAbsolutePath().normalize();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) {
            path = "/index.html";                  // home page
        }

        // Build the file path and make sure it stays inside the web folder (security)
        Path file = WEB_FOLDER.resolve(path.substring(1)).normalize();
        if (!file.startsWith(WEB_FOLDER) || !Files.isRegularFile(file)) {
            byte[] msg = "404 - Page not found".getBytes();
            exchange.sendResponseHeaders(404, msg.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(msg);
            }
            return;
        }

        byte[] bytes = Files.readAllBytes(file);
        exchange.getResponseHeaders().set("Content-Type", contentType(file.toString()));
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    // Tells the browser what kind of file it is receiving
    private String contentType(String name) {
        if (name.endsWith(".html")) return "text/html; charset=UTF-8";
        if (name.endsWith(".css"))  return "text/css; charset=UTF-8";
        if (name.endsWith(".js"))   return "application/javascript; charset=UTF-8";
        return "application/octet-stream";
    }
}
