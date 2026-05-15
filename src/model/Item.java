package model;

import util.JsonUtil;

public class Item {
    private int id;
    private String name;
    private int categoryId;
    private String categoryName;
    private double price;
    private int stock;
    private String unit;
    private String createdAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String toJson() {
        String cat = categoryName == null ? "" : categoryName;
        String created = createdAt == null ? "" : createdAt;
        return "{\"id\":" + id + ",\"name\":\"" + JsonUtil.escape(name) + "\",\"categoryId\":" + categoryId + ",\"categoryName\":\"" + JsonUtil.escape(cat) + "\",\"price\":" + price + ",\"stock\":" + stock + ",\"unit\":\"" + JsonUtil.escape(unit) + "\",\"createdAt\":\"" + JsonUtil.escape(created) + "\"}";
    }
}
