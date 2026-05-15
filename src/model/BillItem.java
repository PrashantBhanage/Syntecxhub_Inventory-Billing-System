package model;

import util.JsonUtil;

public class BillItem {
    private int id;
    private int billId;
    private int itemId;
    private String itemName;
    private double price;
    private int quantity;
    private double total;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getBillId() { return billId; }
    public void setBillId(int billId) { this.billId = billId; }
    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String toJson() {
        return "{\"id\":" + id + ",\"billId\":" + billId + ",\"itemId\":" + itemId + ",\"itemName\":\"" + JsonUtil.escape(itemName) + "\",\"price\":" + price + ",\"quantity\":" + quantity + ",\"total\":" + total + "}";
    }
}
