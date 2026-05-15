package handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import dao.ItemDAO;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import model.Item;
import util.JsonUtil;

public class ItemHandler implements HttpHandler {
    private final ItemDAO dao = new ItemDAO();

    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            if ("OPTIONS".equals(method)) {
                send(exchange, 200, "{}");
                return;
            }
            HashMap<String, String> query = queryMap(exchange.getRequestURI().getQuery());
            if ("GET".equals(method)) {
                if (query.containsKey("id")) {
                    Item i = dao.getById(Integer.parseInt(query.get("id")));
                    send(exchange, i == null ? 404 : 200, i == null ? "{\"error\":\"Not Found\"}" : i.toJson());
                } else {
                    List<Item> list = dao.getAll();
                    ArrayList<String> parts = new ArrayList<>();
                    for (Item i : list) parts.add(i.toJson());
                    send(exchange, 200, "[" + String.join(",", parts) + "]");
                }
                return;
            }
            if ("POST".equals(method)) {
                String body = readBody(exchange);
                Item item = parseItem(body);
                int id = dao.add(item);
                send(exchange, 200, "{\"id\":" + id + "}");
                return;
            }
            if ("PUT".equals(method)) {
                String body = readBody(exchange);
                Item item = parseItem(body);
                item.setId(JsonUtil.parseInt(body, "id"));
                boolean success = dao.update(item);
                send(exchange, 200, "{\"success\":" + success + "}");
                return;
            }
            if ("DELETE".equals(method)) {
                int id = Integer.parseInt(query.getOrDefault("id", "0"));
                boolean success = dao.delete(id);
                send(exchange, 200, "{\"success\":" + success + "}");
                return;
            }
            send(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
        } catch (Exception ex) {
            send(exchange, 500, "{\"error\":\"" + JsonUtil.escape(ex.getMessage()) + "\"}");
        }
    }

    private Item parseItem(String body) {
        Item item = new Item();
        item.setName(JsonUtil.parseString(body, "name"));
        item.setCategoryId(JsonUtil.parseInt(body, "categoryId"));
        item.setPrice(JsonUtil.parseDouble(body, "price"));
        item.setStock(JsonUtil.parseInt(body, "stock"));
        item.setUnit(JsonUtil.parseString(body, "unit"));
        return item;
    }

    private HashMap<String, String> queryMap(String query) {
        HashMap<String, String> map = new HashMap<>();
        if (query == null || query.isEmpty()) return map;
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) map.put(kv[0], kv[1]);
        }
        return map;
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
