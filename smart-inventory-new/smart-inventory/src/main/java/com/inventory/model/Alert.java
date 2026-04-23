package com.inventory.model;

public class Alert {
    private int materialId;
    private String materialName;
    private String type;
    private String message;
    private String severity;

    public Alert() {}

    public Alert(int materialId, String materialName, String type, String message, String severity) {
        this.materialId = materialId;
        this.materialName = materialName;
        this.type = type;
        this.message = message;
        this.severity = severity;
    }

    public int getMaterialId() { return materialId; }
    public void setMaterialId(int materialId) { this.materialId = materialId; }
    public String getMaterialName() { return materialName; }
    public void setMaterialName(String materialName) { this.materialName = materialName; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
}
