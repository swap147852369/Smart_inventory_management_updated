package com.inventory.model;

public class CriticalMaterialAlert {
    private int materialId;
    private int currentStock;
    private int safetyStock;
    private int shortage;
    private String severity;

    public CriticalMaterialAlert() {}

    public CriticalMaterialAlert(int materialId, int currentStock, int safetyStock, int shortage, String severity) {
        this.materialId = materialId;
        this.currentStock = currentStock;
        this.safetyStock = safetyStock;
        this.shortage = shortage;
        this.severity = severity;
    }

    public int getMaterialId() {
        return materialId;
    }

    public void setMaterialId(int materialId) {
        this.materialId = materialId;
    }

    public int getCurrentStock() {
        return currentStock;
    }

    public void setCurrentStock(int currentStock) {
        this.currentStock = currentStock;
    }

    public int getSafetyStock() {
        return safetyStock;
    }

    public void setSafetyStock(int safetyStock) {
        this.safetyStock = safetyStock;
    }

    public int getShortage() {
        return shortage;
    }

    public void setShortage(int shortage) {
        this.shortage = shortage;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }
}