package model;

import java.util.ArrayList;
import java.util.List;
import util.JsonUtil;

public class Bill {
    private int id;
    private String customerName;
    private String customerPhone;
    private double subtotal;
    private double taxPercent;
    private double taxAmount;
    private double discount;
    private double total;
    private String paymentMode;
    private String createdAt;
    private int itemCount;
    private List<BillItem> items = new ArrayList<>();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    public double getTaxPercent() { return taxPercent; }
    public void setTaxPercent(double taxPercent) { this.taxPercent = taxPercent; }
    public double getTaxAmount() { return taxAmount; }
    public void setTaxAmount(double taxAmount) { this.taxAmount = taxAmount; }
    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public int getItemCount() { return itemCount; }
    public void setItemCount(int itemCount) { this.itemCount = itemCount; }
    public List<BillItem> getItems() { return items; }
    public void setItems(List<BillItem> items) { this.items = items; }

    public String toJson() {
        String created = createdAt == null ? "" : createdAt;
        String phone = customerPhone == null ? "" : customerPhone;
        StringBuilder sb = new StringBuilder();
        sb.append("{\"id\":").append(id)
          .append(",\"customerName\":\"").append(JsonUtil.escape(customerName)).append("\"")
          .append(",\"customerPhone\":\"").append(JsonUtil.escape(phone)).append("\"")
          .append(",\"subtotal\":").append(subtotal)
          .append(",\"taxPercent\":").append(taxPercent)
          .append(",\"taxAmount\":").append(taxAmount)
          .append(",\"discount\":").append(discount)
          .append(",\"total\":").append(total)
          .append(",\"paymentMode\":\"").append(JsonUtil.escape(paymentMode)).append("\"")
          .append(",\"createdAt\":\"").append(JsonUtil.escape(created)).append("\"")
          .append(",\"itemCount\":").append(itemCount)
          .append(",\"items\":[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(items.get(i).toJson());
        }
        sb.append("]}");
        return sb.toString();
    }
}
