package com.inventory.model;

import java.util.List;

public class SimulationResult {
    private int materialId;
    private String materialName;
    private List<DayStock> forecast;

    public SimulationResult() {}

    public int getMaterialId() { return materialId; }
    public void setMaterialId(int materialId) { this.materialId = materialId; }
    public String getMaterialName() { return materialName; }
    public void setMaterialName(String materialName) { this.materialName = materialName; }
    public List<DayStock> getForecast() { return forecast; }
    public void setForecast(List<DayStock> forecast) { this.forecast = forecast; }

    public static class DayStock {
        private String date;
        private int stock;
        private String note;

        public DayStock(String date, int stock, String note) {
            this.date = date;
            this.stock = stock;
            this.note = note;
        }

        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public int getStock() { return stock; }
        public void setStock(int stock) { this.stock = stock; }
        public String getNote() { return note; }
        public void setNote(String note) { this.note = note; }
    }
}
