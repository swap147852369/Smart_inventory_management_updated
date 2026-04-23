package com.inventory.model;

public class Material {
    private int materialId;
    private String materialName;
    private int currentStock;
    private int reorderLevel;
    private int maxStock;
    private int leadTime;
    private int safetyStock;
    private int moq;
    private int dailyConsumption;

    public Material() {}

    public Material(int materialId, String materialName, int currentStock, int reorderLevel,
                    int maxStock, int leadTime, int safetyStock, int moq, int dailyConsumption) {
        this.materialId = materialId;
        this.materialName = materialName;
        this.currentStock = currentStock;
        this.reorderLevel = reorderLevel;
        this.maxStock = maxStock;
        this.leadTime = leadTime;
        this.safetyStock = safetyStock;
        this.moq = moq;
        this.dailyConsumption = dailyConsumption;
    }

    public int getMaterialId() { return materialId; }
    public void setMaterialId(int materialId) { this.materialId = materialId; }
    public String getMaterialName() { return materialName; }
    public void setMaterialName(String materialName) { this.materialName = materialName; }
    public int getCurrentStock() { return currentStock; }
    public void setCurrentStock(int currentStock) { this.currentStock = currentStock; }
    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }
    public int getMaxStock() { return maxStock; }
    public void setMaxStock(int maxStock) { this.maxStock = maxStock; }
    public int getLeadTime() { return leadTime; }
    public void setLeadTime(int leadTime) { this.leadTime = leadTime; }
    public int getSafetyStock() { return safetyStock; }
    public void setSafetyStock(int safetyStock) { this.safetyStock = safetyStock; }
    public int getMoq() { return moq; }
    public void setMoq(int moq) { this.moq = moq; }
    public int getDailyConsumption() { return dailyConsumption; }
    public void setDailyConsumption(int dailyConsumption) { this.dailyConsumption = dailyConsumption; }
}
