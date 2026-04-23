package com.inventory.service;

import com.inventory.model.Material;
import com.inventory.model.StockLog;
import com.inventory.util.CSVReaderUtil;
import com.inventory.util.DataPathConfig;
import com.opencsv.CSVWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class StockLogService {

    @Autowired private CSVReaderUtil csvReaderUtil;
    @Autowired private DataPathConfig pathConfig;
    @Autowired private MaterialService materialService;

    public List<StockLog> getStockLogs(int materialId) {
        return readAllLogs().stream()
                .filter(log -> log.getMaterialId() == materialId)
                .sorted(Comparator.comparing(StockLogService::parseDate).thenComparingInt(StockLog::getLogId))
                .collect(Collectors.toList());
    }

    public void addStockLog(int materialId, int inward, int outward, String referenceType, int referenceId) {
        appendStockLog(materialId, inward, outward, referenceType, referenceId);
    }

    private StockLog appendStockLog(int materialId, int inward, int outward, String referenceType, int referenceId) {
        if (materialId <= 0) {
            throw new IllegalArgumentException("Material ID is required.");
        }
        if (inward < 0 || outward < 0) {
            throw new IllegalArgumentException("Inward and outward values must be non-negative.");
        }
        if ("PO".equalsIgnoreCase(referenceType) && inward == 0 && outward == 0) {
            // allowed: planned PO entry
        } else if (inward == 0 && outward == 0) {
            throw new IllegalArgumentException("At least one of inward or outward must be non-zero.");
        }

        String path = pathConfig.getStockLogPath();
        ensureHeader(path);
        List<StockLog> allLogs = readAllLogs();

        int openingStock = getLastClosingStock(allLogs, materialId)
                .orElseGet(() -> computeOpeningFromMaterial(materialId, inward, outward));
        int closingStock = openingStock + inward - outward;
        if (closingStock < 0) {
            throw new IllegalStateException("Stock movement would produce negative closing stock.");
        }

        int nextId = csvReaderUtil.getNextId(path, 0);
        StockLog log = new StockLog();
        log.setLogId(nextId);
        log.setMaterialId(materialId);
        log.setDate(LocalDate.now().toString());
        log.setOpeningStock(openingStock);
        log.setInward(inward);
        log.setOutward(outward);
        log.setClosingStock(closingStock);
        log.setReferenceType(referenceType);
        log.setReferenceId(referenceId);

        appendRowDirect(path, serializeLog(log));
        System.out.println("Stock log added: material=" + materialId + " type=" + referenceType + " ref=" + referenceId + " opening=" + openingStock + " closing=" + closingStock);
        return log;
    }

    private void appendRowDirect(String path, String[] row) {
        try (CSVWriter writer = new CSVWriter(new FileWriter(path, true))) {
            writer.writeNext(row);
        } catch (IOException e) {
            throw new RuntimeException("Unable to write stock log row: " + e.getMessage(), e);
        }
    }

    public StockLog recordOrder(int orderId, int materialId, String date, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Order quantity must be positive");
        }
        Material material = materialService.getMaterialById(materialId)
                .orElseThrow(() -> new RuntimeException("Material not found: " + materialId));
        if (!materialService.adjustStock(materialId, -quantity)) {
            throw new RuntimeException("Cannot reduce stock below zero for material " + materialId);
        }
        return appendStockLog(materialId, 0, quantity, "ORDER", orderId);
    }

    public StockLog recordPO(int poId, int materialId, String date) {
        return appendStockLog(materialId, 0, 0, "PO", poId);
    }

    public StockLog recordGRN(int poId, int materialId, String date, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("GRN quantity must be greater than zero.");
        }
        materialService.adjustStock(materialId, quantity);
        return appendStockLog(materialId, quantity, 0, "GRN", poId);
    }

    private Optional<Integer> getLastClosingStock(List<StockLog> allLogs, int materialId) {
        return allLogs.stream()
                .filter(log -> log.getMaterialId() == materialId)
                .sorted(Comparator.comparing(StockLogService::parseDate).thenComparingInt(StockLog::getLogId))
                .map(StockLog::getClosingStock)
                .reduce((first, second) -> second);
    }

    private int computeOpeningFromMaterial(int materialId, int inward, int outward) {
        Material material = materialService.getMaterialById(materialId)
                .orElseThrow(() -> new RuntimeException("Material not found: " + materialId));
        int currentStock = material.getCurrentStock();
        return currentStock - inward + outward;
    }

    private List<StockLog> readAllLogs() {
        List<String[]> rows = csvReaderUtil.readAll(pathConfig.getStockLogPath());
        List<StockLog> logs = new ArrayList<>();
        for (String[] row : rows) {
            if (row.length < 9) {
                continue;
            }
            try {
                logs.add(parseLog(row));
            } catch (Exception ignored) {
            }
        }
        return logs;
    }

    private void ensureHeader(String path) {
        File file = new File(path);
        if (!file.exists() || file.length() == 0) {
            try (CSVWriter writer = new CSVWriter(new FileWriter(path, false))) {
                writer.writeNext(new String[]{
                        "log_id", "material_id", "date", "opening_stock", "inward", "outward", "closing_stock", "reference_type", "reference_id"
                });
            } catch (IOException e) {
                throw new RuntimeException("Unable to initialize stock log file: " + e.getMessage(), e);
            }
        }
    }

    private StockLog parseLog(String[] row) {
        return new StockLog(
                Integer.parseInt(row[0].trim()),
                Integer.parseInt(row[1].trim()),
                row[2].trim(),
                Integer.parseInt(row[3].trim()),
                Integer.parseInt(row[4].trim()),
                Integer.parseInt(row[5].trim()),
                Integer.parseInt(row[6].trim()),
                row[7].trim(),
                Integer.parseInt(row[8].trim())
        );
    }

    private String[] serializeLog(StockLog log) {
        return new String[]{
                String.valueOf(log.getLogId()),
                String.valueOf(log.getMaterialId()),
                log.getDate(),
                String.valueOf(log.getOpeningStock()),
                String.valueOf(log.getInward()),
                String.valueOf(log.getOutward()),
                String.valueOf(log.getClosingStock()),
                log.getReferenceType(),
                String.valueOf(log.getReferenceId())
        };
    }

    private static LocalDate parseDate(StockLog log) {
        try {
            return LocalDate.parse(log.getDate());
        } catch (Exception e) {
            return LocalDate.MIN;
        }
    }
}
