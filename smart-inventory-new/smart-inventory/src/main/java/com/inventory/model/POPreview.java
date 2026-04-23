package com.inventory.model;

public class POPreview {
    private int materialId;
    private String materialName;
    private int calculatedQty;
    private String suggestedDeliveryDate;
    private int currentStock;
    private int demand;
    private int incomingStock;
    private int safetyStock;

    public POPreview() {}

    public int getMaterialId() { return materialId; }
    public void setMaterialId(int materialId) { this.materialId = materialId; }
    public String getMaterialName() { return materialName; }
    public void setMaterialName(String materialName) { this.materialName = materialName; }
    public int getCalculatedQty() { return calculatedQty; }
    public void setCalculatedQty(int calculatedQty) { this.calculatedQty = calculatedQty; }
    public String getSuggestedDeliveryDate() { return suggestedDeliveryDate; }
    public void setSuggestedDeliveryDate(String suggestedDeliveryDate) { this.suggestedDeliveryDate = suggestedDeliveryDate; }
    public int getCurrentStock() { return currentStock; }
    public void setCurrentStock(int currentStock) { this.currentStock = currentStock; }
    public int getDemand() { return demand; }
    public void setDemand(int demand) { this.demand = demand; }
    public int getIncomingStock() { return incomingStock; }
    public void setIncomingStock(int incomingStock) { this.incomingStock = incomingStock; }
    public int getSafetyStock() { return safetyStock; }
    public void setSafetyStock(int safetyStock) { this.safetyStock = safetyStock; }
}
