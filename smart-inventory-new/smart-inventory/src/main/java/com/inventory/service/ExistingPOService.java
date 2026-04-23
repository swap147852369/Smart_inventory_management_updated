package com.inventory.service;

import com.inventory.model.ExistingPO;
import com.inventory.util.CsvUtil;
import com.inventory.util.DataPathConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExistingPOService {

    @Autowired private CsvUtil csvUtil;
    @Autowired private DataPathConfig pathConfig;

    public List<ExistingPO> getAllExistingPOs() {
        List<String[]> rows = csvUtil.readAll(pathConfig.getExistingPOPath());
        List<ExistingPO> pos = new ArrayList<>();
        for (String[] row : rows) {
            try {
                pos.add(parseExistingPO(row));
            } catch (Exception ignored) {}
        }
        return pos;
    }

    public List<ExistingPO> getByMaterial(int materialId) {
        return getAllExistingPOs().stream()
                .filter(p -> p.getMaterialId() == materialId)
                .collect(Collectors.toList());
    }

    public int getIncomingStock(int materialId) {
        return getByMaterial(materialId).stream()
                .filter(p -> !"RECEIVED".equalsIgnoreCase(p.getStatus()))
                .mapToInt(p -> p.getOrderQty() - p.getReceivedQty())
                .sum();
    }

    public String getEarliestDeliveryDate(int materialId) {
        return getByMaterial(materialId).stream()
                .filter(p -> !"RECEIVED".equalsIgnoreCase(p.getStatus()))
                .map(ExistingPO::getExpectedDeliveryDate)
                .sorted()
                .findFirst()
                .orElse(null);
    }

    private ExistingPO parseExistingPO(String[] row) {
        return new ExistingPO(
                Integer.parseInt(row[0].trim()),
                Integer.parseInt(row[1].trim()),
                Integer.parseInt(row[2].trim()),
                Integer.parseInt(row[3].trim()),
                row[4].trim(),
                row[5].trim(),
                row[6].trim()
        );
    }
}