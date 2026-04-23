package com.inventory.model;

public class CustomerOrder {
    private int orderId;
    private int materialId;
    private int quantity;
    private String orderDate;
    private String orderDeadline;
    private String status;

    public CustomerOrder() {}

    public CustomerOrder(int orderId, int materialId, int quantity, String orderDate, String orderDeadline, String status) {
        this.orderId = orderId;
        this.materialId = materialId;
        this.quantity = quantity;
        this.orderDate = orderDate;
        this.orderDeadline = orderDeadline;
        this.status = status;
    }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public int getMaterialId() { return materialId; }
    public void setMaterialId(int materialId) { this.materialId = materialId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getOrderDate() { return orderDate; }
    public void setOrderDate(String orderDate) { this.orderDate = orderDate; }
    public String getOrderDeadline() { return orderDeadline; }
    public void setOrderDeadline(String orderDeadline) { this.orderDeadline = orderDeadline; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
