package com.inventory.model;

public class StockLog {
    private int logId;
    private int materialId;
    private String date;
    private int openingStock;
    private int inward;
    private int outward;
    private int closingStock;
    private String referenceType;
    private int referenceId;

    public StockLog() {}

    public StockLog(int logId, int materialId, String date, int openingStock,
                    int inward, int outward, int closingStock,
                    String referenceType, int referenceId) {
        this.logId = logId;
        this.materialId = materialId;
        this.date = date;
        this.openingStock = openingStock;
        this.inward = inward;
        this.outward = outward;
        this.closingStock = closingStock;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
    }

    public int getLogId() { return logId; }
    public void setLogId(int logId) { this.logId = logId; }
    public int getMaterialId() { return materialId; }
    public void setMaterialId(int materialId) { this.materialId = materialId; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public int getOpeningStock() { return openingStock; }
    public void setOpeningStock(int openingStock) { this.openingStock = openingStock; }
    public int getInward() { return inward; }
    public void setInward(int inward) { this.inward = inward; }
    public int getOutward() { return outward; }
    public void setOutward(int outward) { this.outward = outward; }
    public int getClosingStock() { return closingStock; }
    public void setClosingStock(int closingStock) { this.closingStock = closingStock; }
    public String getReferenceType() { return referenceType; }
    public void setReferenceType(String referenceType) { this.referenceType = referenceType; }
    public int getReferenceId() { return referenceId; }
    public void setReferenceId(int referenceId) { this.referenceId = referenceId; }
}
