package handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import dao.CategoryDAO;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import model.Category;
import util.JsonUtil;

public class CategoryHandler implements HttpHandler {
    private final CategoryDAO dao = new CategoryDAO();

    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            if ("OPTIONS".equals(method)) {
                send(exchange, 200, "{}");
                return;
            }
            if ("GET".equals(method)) {
                List<Category> list = dao.getAll();
                ArrayList<String> parts = new ArrayList<>();
                for (Category c : list) parts.add(c.toJson());
                send(exchange, 200, "[" + String.join(",", parts) + "]");
                return;
            }
            if ("POST".equals(method)) {
                String body = readBody(exchange);
                Category c = new Category();
                c.setName(JsonUtil.parseString(body, "name"));
                int id = dao.add(c);
                send(exchange, 200, "{\"id\":" + id + "}");
                return;
            }
            send(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
        } catch (Exception ex) {
            send(exchange, 500, "{\"error\":\"" + JsonUtil.escape(ex.getMessage()) + "\"}");
        }
    }

    private String readBody(HttpExchange exchange) throws IOException {
        InputStream in = exchange.getRequestBody();
        return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }

    private void send(HttpExchange ex, int code, String body) throws IOException {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        ex.getResponseHeaders().set("Content-Type", "application/json");
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
