package handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import dao.BillDAO;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import model.Bill;
import model.BillItem;
import util.JsonUtil;

public class BillHandler implements HttpHandler {
    private final BillDAO dao = new BillDAO();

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
                    Bill bill = dao.getById(Integer.parseInt(query.get("id")));
                    send(exchange, bill == null ? 404 : 200, bill == null ? "{\"error\":\"Not Found\"}" : bill.toJson());
                } else {
                    List<Bill> list = dao.getAll();
                    ArrayList<String> parts = new ArrayList<>();
                    for (Bill b : list) parts.add(b.toJson());
                    send(exchange, 200, "[" + String.join(",", parts) + "]");
                }
                return;
            }
            if ("POST".equals(method)) {
                String body = readBody(exchange);
                Bill bill = new Bill();
                bill.setCustomerName(JsonUtil.parseString(body, "customerName"));
                bill.setCustomerPhone(JsonUtil.parseString(body, "customerPhone"));
                bill.setSubtotal(JsonUtil.parseDouble(body, "subtotal"));
                bill.setTaxPercent(JsonUtil.parseDouble(body, "taxPercent"));
                bill.setTaxAmount(JsonUtil.parseDouble(body, "taxAmount"));
                bill.setDiscount(JsonUtil.parseDouble(body, "discount"));
                bill.setTotal(JsonUtil.parseDouble(body, "total"));
                bill.setPaymentMode(JsonUtil.parseString(body, "paymentMode"));

                List<BillItem> items = new ArrayList<>();
                String[] rawItems = JsonUtil.parseArray(body, "items");
                for (String raw : rawItems) {
                    BillItem bi = new BillItem();
                    bi.setItemId(JsonUtil.parseInt(raw, "itemId"));
                    bi.setItemName(JsonUtil.parseString(raw, "itemName"));
                    bi.setPrice(JsonUtil.parseDouble(raw, "price"));
                    bi.setQuantity(JsonUtil.parseInt(raw, "quantity"));
                    bi.setTotal(JsonUtil.parseDouble(raw, "total"));
                    items.add(bi);
                }

                int id = dao.createBill(bill, items);
                send(exchange, 200, "{\"id\":" + id + "}");
                return;
            }
            if ("DELETE".equals(method)) {
                int id = Integer.parseInt(query.getOrDefault("id", "0"));
                boolean success = dao.deleteBill(id);
                send(exchange, 200, "{\"success\":" + success + "}");
                return;
            }
            send(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
        } catch (Exception ex) {
            send(exchange, 500, "{\"error\":\"" + JsonUtil.escape(ex.getMessage()) + "\"}");
        }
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
