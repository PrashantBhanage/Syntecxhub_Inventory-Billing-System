package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import model.Bill;
import model.BillItem;

public class BillDAO {
    public List<Bill> getAll() throws Exception {
        List<Bill> list = new ArrayList<>();
        String sql = "SELECT b.id, b.customer_name, b.customer_phone, b.subtotal, b.tax_percent, b.tax_amount, b.discount, b.total, b.payment_mode, b.created_at, COUNT(bi.id) AS item_count FROM bills b LEFT JOIN bill_items bi ON b.id = bi.bill_id GROUP BY b.id ORDER BY b.id DESC";
        try (Connection conn = DBManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Bill bill = new Bill();
                bill.setId(rs.getInt("id"));
                bill.setCustomerName(rs.getString("customer_name"));
                bill.setCustomerPhone(rs.getString("customer_phone"));
                bill.setSubtotal(rs.getDouble("subtotal"));
                bill.setTaxPercent(rs.getDouble("tax_percent"));
                bill.setTaxAmount(rs.getDouble("tax_amount"));
                bill.setDiscount(rs.getDouble("discount"));
                bill.setTotal(rs.getDouble("total"));
                bill.setPaymentMode(rs.getString("payment_mode"));
                bill.setCreatedAt(String.valueOf(rs.getTimestamp("created_at")));
                bill.setItemCount(rs.getInt("item_count"));
                list.add(bill);
            }
        }
        return list;
    }

    public Bill getById(int id) throws Exception {
        Bill bill = null;
        String billSql = "SELECT id, customer_name, customer_phone, subtotal, tax_percent, tax_amount, discount, total, payment_mode, created_at FROM bills WHERE id = ?";
        String itemSql = "SELECT id, bill_id, item_id, item_name, price, quantity, total FROM bill_items WHERE bill_id = ? ORDER BY id";
        try (Connection conn = DBManager.getConnection(); PreparedStatement billPs = conn.prepareStatement(billSql)) {
            billPs.setInt(1, id);
            try (ResultSet rs = billPs.executeQuery()) {
                if (rs.next()) {
                    bill = new Bill();
                    bill.setId(rs.getInt("id"));
                    bill.setCustomerName(rs.getString("customer_name"));
                    bill.setCustomerPhone(rs.getString("customer_phone"));
                    bill.setSubtotal(rs.getDouble("subtotal"));
                    bill.setTaxPercent(rs.getDouble("tax_percent"));
                    bill.setTaxAmount(rs.getDouble("tax_amount"));
                    bill.setDiscount(rs.getDouble("discount"));
                    bill.setTotal(rs.getDouble("total"));
                    bill.setPaymentMode(rs.getString("payment_mode"));
                    bill.setCreatedAt(String.valueOf(rs.getTimestamp("created_at")));
                }
            }
            if (bill != null) {
                try (PreparedStatement itemPs = conn.prepareStatement(itemSql)) {
                    itemPs.setInt(1, id);
                    try (ResultSet rs = itemPs.executeQuery()) {
                        List<BillItem> items = new ArrayList<>();
                        while (rs.next()) {
                            BillItem bi = new BillItem();
                            bi.setId(rs.getInt("id"));
                            bi.setBillId(rs.getInt("bill_id"));
                            bi.setItemId(rs.getInt("item_id"));
                            bi.setItemName(rs.getString("item_name"));
                            bi.setPrice(rs.getDouble("price"));
                            bi.setQuantity(rs.getInt("quantity"));
                            bi.setTotal(rs.getDouble("total"));
                            items.add(bi);
                        }
                        bill.setItems(items);
                    }
                }
            }
        }
        return bill;
    }

    public int createBill(Bill bill, List<BillItem> billItems) throws Exception {
        String billSql = "INSERT INTO bills(customer_name, customer_phone, subtotal, tax_percent, tax_amount, discount, total, payment_mode) VALUES(?,?,?,?,?,?,?,?)";
        String itemSql = "INSERT INTO bill_items(bill_id, item_id, item_name, price, quantity, total) VALUES(?,?,?,?,?,?)";
        String stockCheckSql = "SELECT stock FROM items WHERE id = ? FOR UPDATE";
        String stockUpdateSql = "UPDATE items SET stock = stock - ? WHERE id = ?";
        try (Connection conn = DBManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                HashMap<Integer, Integer> stockMap = new HashMap<>();
                for (BillItem bi : billItems) {
                    try (PreparedStatement stockCheck = conn.prepareStatement(stockCheckSql)) {
                        stockCheck.setInt(1, bi.getItemId());
                        try (ResultSet rs = stockCheck.executeQuery()) {
                            if (!rs.next()) throw new RuntimeException("Item not found: " + bi.getItemId());
                            stockMap.put(bi.getItemId(), rs.getInt("stock"));
                        }
                    }
                    if (stockMap.get(bi.getItemId()) < bi.getQuantity()) throw new RuntimeException("Insufficient stock for item: " + bi.getItemName());
                }

                int billId = 0;
                try (PreparedStatement billPs = conn.prepareStatement(billSql, Statement.RETURN_GENERATED_KEYS)) {
                    billPs.setString(1, bill.getCustomerName());
                    billPs.setString(2, bill.getCustomerPhone());
                    billPs.setDouble(3, bill.getSubtotal());
                    billPs.setDouble(4, bill.getTaxPercent());
                    billPs.setDouble(5, bill.getTaxAmount());
                    billPs.setDouble(6, bill.getDiscount());
                    billPs.setDouble(7, bill.getTotal());
                    billPs.setString(8, bill.getPaymentMode());
                    billPs.executeUpdate();
                    try (ResultSet rs = billPs.getGeneratedKeys()) {
                        if (rs.next()) billId = rs.getInt(1);
                    }
                }

                for (BillItem bi : billItems) {
                    try (PreparedStatement itemPs = conn.prepareStatement(itemSql)) {
                        itemPs.setInt(1, billId);
                        itemPs.setInt(2, bi.getItemId());
                        itemPs.setString(3, bi.getItemName());
                        itemPs.setDouble(4, bi.getPrice());
                        itemPs.setInt(5, bi.getQuantity());
                        itemPs.setDouble(6, bi.getTotal());
                        itemPs.executeUpdate();
                    }
                    try (PreparedStatement stockUpdate = conn.prepareStatement(stockUpdateSql)) {
                        stockUpdate.setInt(1, bi.getQuantity());
                        stockUpdate.setInt(2, bi.getItemId());
                        stockUpdate.executeUpdate();
                    }
                }
                conn.commit();
                return billId;
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean deleteBill(int id) throws Exception {
        String selectSql = "SELECT item_id, quantity FROM bill_items WHERE bill_id = ?";
        String restoreSql = "UPDATE items SET stock = stock + ? WHERE id = ?";
        String deleteItemsSql = "DELETE FROM bill_items WHERE bill_id = ?";
        String deleteBillSql = "DELETE FROM bills WHERE id = ?";
        try (Connection conn = DBManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                List<int[]> restoreList = new ArrayList<>();
                try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) restoreList.add(new int[]{rs.getInt("item_id"), rs.getInt("quantity")});
                    }
                }

                for (int[] row : restoreList) {
                    try (PreparedStatement ps = conn.prepareStatement(restoreSql)) {
                        ps.setInt(1, row[1]);
                        ps.setInt(2, row[0]);
                        ps.executeUpdate();
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(deleteItemsSql)) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                int affected;
                try (PreparedStatement ps = conn.prepareStatement(deleteBillSql)) {
                    ps.setInt(1, id);
                    affected = ps.executeUpdate();
                }
                conn.commit();
                return affected > 0;
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
