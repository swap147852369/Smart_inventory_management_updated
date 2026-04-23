package com.inventory.model;

public class PurchaseOrder {
    private int poId;
    private int materialId;
    private int orderQty;
    private String orderDate;
    private String deliveryDate;
    private String status;
    private String arrivalStatus;
    private String type;

    public PurchaseOrder() {}

    public PurchaseOrder(int poId, int materialId, int orderQty, String orderDate,
                         String deliveryDate, String status, String arrivalStatus, String type) {
        this.poId = poId;
        this.materialId = materialId;
        this.orderQty = orderQty;
        this.orderDate = orderDate;
        this.deliveryDate = deliveryDate;
        this.status = status;
        this.arrivalStatus = arrivalStatus;
        this.type = type;
    }

    public int getPoId() { return poId; }
    public void setPoId(int poId) { this.poId = poId; }
    public int getMaterialId() { return materialId; }
    public void setMaterialId(int materialId) { this.materialId = materialId; }
    public int getOrderQty() { return orderQty; }
    public void setOrderQty(int orderQty) { this.orderQty = orderQty; }
    public String getOrderDate() { return orderDate; }
    public void setOrderDate(String orderDate) { this.orderDate = orderDate; }
    public String getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(String deliveryDate) { this.deliveryDate = deliveryDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getArrivalStatus() { return arrivalStatus; }
    public void setArrivalStatus(String arrivalStatus) { this.arrivalStatus = arrivalStatus; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
