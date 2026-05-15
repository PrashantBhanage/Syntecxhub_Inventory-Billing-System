package handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Path;

public class StaticHandler implements HttpHandler {
    private final Path webRoot;

    public StaticHandler(String webRoot) {
        this.webRoot = Path.of(webRoot).toAbsolutePath().normalize();
    }

    public void handle(HttpExchange exchange) throws IOException {
        String reqPath = exchange.getRequestURI().getPath();
        if (reqPath.equals("/")) reqPath = "/index.html";
        Path resolved = webRoot.resolve(reqPath.substring(1)).normalize();
        if (!resolved.startsWith(webRoot) || !resolved.toFile().exists() || resolved.toFile().isDirectory()) {
            sendText(exchange, 404, "Not Found", "text/plain");
            return;
        }
        File file = resolved.toFile();
        exchange.getResponseHeaders().set("Content-Type", mime(file.getName()));
        exchange.sendResponseHeaders(200, file.length());
        try (FileInputStream fis = new FileInputStream(file); OutputStream os = exchange.getResponseBody()) {
            fis.transferTo(os);
        }
    }

    private String mime(String fileName) {
        String name = fileName.toLowerCase();
        if (name.endsWith(".html")) return "text/html; charset=utf-8";
        if (name.endsWith(".css")) return "text/css; charset=utf-8";
        if (name.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (name.endsWith(".json")) return "application/json; charset=utf-8";
        if (name.endsWith(".png")) return "image/png";
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) return "image/jpeg";
        if (name.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }

    private void sendText(HttpExchange exchange, int code, String data, String contentType) throws IOException {
        byte[] bytes = data.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=utf-8");
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
