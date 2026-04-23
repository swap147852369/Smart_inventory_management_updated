package com.inventory.service;

import com.inventory.model.CriticalMaterialAlert;
import com.inventory.model.Material;
import com.inventory.util.CsvUtil;
import com.inventory.util.DataPathConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class MaterialService {

    @Autowired private CsvUtil csvUtil;
    @Autowired private DataPathConfig pathConfig;

    public List<Material> getAllMaterials() {
        List<String[]> rows = csvUtil.readAll(pathConfig.getMaterialsPath());
        List<Material> materials = new ArrayList<>();
        for (String[] row : rows) {
            try {
                materials.add(parseMaterial(row));
            } catch (Exception ignored) {}
        }
        return materials;
    }

    public Optional<Material> getMaterialById(int materialId) {
        return getAllMaterials().stream()
                .filter(m -> m.getMaterialId() == materialId)
                .findFirst();
    }

    public boolean addStock(int materialId, int quantity) {
        return adjustStock(materialId, quantity);
    }

    public boolean adjustStock(int materialId, int delta) {
        String path = pathConfig.getMaterialsPath();
        String[] header = csvUtil.readHeader(path);
        List<String[]> rows = csvUtil.readAll(path);
        boolean found = false;
        for (String[] row : rows) {
            try {
                int id = Integer.parseInt(row[0].trim());
                if (id == materialId) {
                    int current = Integer.parseInt(row[2].trim());
                    int updated = current + delta;
                    if (updated < 0) {
                        return false;
                    }
                    row[2] = String.valueOf(updated);
                    found = true;
                    break;
                }
            } catch (NumberFormatException ignored) {}
        }
        if (found) {
            csvUtil.writeAll(path, header, rows);
        }
        return found;
    }

    public Optional<CriticalMaterialAlert> getLowestCriticalMaterial() {
        return getAllMaterials().stream()
                .filter(material -> material.getCurrentStock() < material.getSafetyStock())
                .sorted((left, right) -> {
                    int stockCompare = Integer.compare(left.getCurrentStock(), right.getCurrentStock());
                    if (stockCompare != 0) {
                        return stockCompare;
                    }
                    int shortageCompare = Integer.compare(getShortage(right), getShortage(left));
                    if (shortageCompare != 0) {
                        return shortageCompare;
                    }
                    return Integer.compare(left.getMaterialId(), right.getMaterialId());
                })
                .findFirst()
                .map(material -> new CriticalMaterialAlert(
                        material.getMaterialId(),
                        material.getCurrentStock(),
                        material.getSafetyStock(),
                        getShortage(material),
                        resolveSeverity(material)
                ));
    }

    private Material parseMaterial(String[] row) {
        return new Material(
                Integer.parseInt(row[0].trim()),
                row[1].trim(),
                Integer.parseInt(row[2].trim()),
                Integer.parseInt(row[3].trim()),
                Integer.parseInt(row[4].trim()),
                Integer.parseInt(row[5].trim()),
                Integer.parseInt(row[6].trim()),
                Integer.parseInt(row[7].trim()),
                Integer.parseInt(row[8].trim())
        );
    }

    private int getShortage(Material material) {
        return material.getSafetyStock() - material.getCurrentStock();
    }

    private String resolveSeverity(Material material) {
        return material.getCurrentStock() * 2 < material.getSafetyStock() ? "CRITICAL" : "LOW";
    }
}
