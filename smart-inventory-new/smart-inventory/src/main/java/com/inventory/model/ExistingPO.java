package com.inventory.model;

public class ExistingPO {
    private int poId;
    private int materialId;
    private int orderQty;
    private int receivedQty;
    private String orderDate;
    private String expectedDeliveryDate;
    private String status;

    public ExistingPO() {}

    public ExistingPO(int poId, int materialId, int orderQty, int receivedQty,
                      String orderDate, String expectedDeliveryDate, String status) {
        this.poId = poId;
        this.materialId = materialId;
        this.orderQty = orderQty;
        this.receivedQty = receivedQty;
        this.orderDate = orderDate;
        this.expectedDeliveryDate = expectedDeliveryDate;
        this.status = status;
    }

    public int getPoId() { return poId; }
    public void setPoId(int poId) { this.poId = poId; }
    public int getMaterialId() { return materialId; }
    public void setMaterialId(int materialId) { this.materialId = materialId; }
    public int getOrderQty() { return orderQty; }
    public void setOrderQty(int orderQty) { this.orderQty = orderQty; }
    public int getReceivedQty() { return receivedQty; }
    public void setReceivedQty(int receivedQty) { this.receivedQty = receivedQty; }
    public String getOrderDate() { return orderDate; }
    public void setOrderDate(String orderDate) { this.orderDate = orderDate; }
    public String getExpectedDeliveryDate() { return expectedDeliveryDate; }
    public void setExpectedDeliveryDate(String expectedDeliveryDate) { this.expectedDeliveryDate = expectedDeliveryDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
