package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Item;

public class ItemDAO {
    public List<Item> getAll() throws Exception {
        List<Item> list = new ArrayList<>();
        String sql = "SELECT i.id, i.name, i.category_id, c.name AS category_name, i.price, i.stock, i.unit, i.created_at FROM items i JOIN categories c ON i.category_id = c.id ORDER BY i.id DESC";
        try (Connection conn = DBManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(fromRs(rs));
        }
        return list;
    }

    public Item getById(int id) throws Exception {
        String sql = "SELECT i.id, i.name, i.category_id, c.name AS category_name, i.price, i.stock, i.unit, i.created_at FROM items i JOIN categories c ON i.category_id = c.id WHERE i.id = ?";
        try (Connection conn = DBManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return fromRs(rs);
            }
        }
        return null;
    }

    public int add(Item item) throws Exception {
        String sql = "INSERT INTO items(name, category_id, price, stock, unit) VALUES(?,?,?,?,?)";
        try (Connection conn = DBManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, item.getName());
            ps.setInt(2, item.getCategoryId());
            ps.setDouble(3, item.getPrice());
            ps.setInt(4, item.getStock());
            ps.setString(5, item.getUnit());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public boolean update(Item item) throws Exception {
        String sql = "UPDATE items SET name = ?, category_id = ?, price = ?, stock = ?, unit = ? WHERE id = ?";
        try (Connection conn = DBManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setInt(2, item.getCategoryId());
            ps.setDouble(3, item.getPrice());
            ps.setInt(4, item.getStock());
            ps.setString(5, item.getUnit());
            ps.setInt(6, item.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStock(int id, int newStock) throws Exception {
        String sql = "UPDATE items SET stock = ? WHERE id = ?";
        try (Connection conn = DBManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newStock);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws Exception {
        String sql = "DELETE FROM items WHERE id = ?";
        try (Connection conn = DBManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Item fromRs(ResultSet rs) throws Exception {
        Item item = new Item();
        item.setId(rs.getInt("id"));
        item.setName(rs.getString("name"));
        item.setCategoryId(rs.getInt("category_id"));
        item.setCategoryName(rs.getString("category_name"));
        item.setPrice(rs.getDouble("price"));
        item.setStock(rs.getInt("stock"));
        item.setUnit(rs.getString("unit"));
        item.setCreatedAt(String.valueOf(rs.getTimestamp("created_at")));
        return item;
    }
}
