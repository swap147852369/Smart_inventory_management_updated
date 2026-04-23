package com.inventory.service;

import com.inventory.model.Material;
import com.inventory.model.PurchaseOrder;
import com.inventory.model.ExistingPO;
import com.inventory.util.CSVReaderUtil;
import com.inventory.util.CSVWriterUtil;
import com.inventory.util.DataPathConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PurchaseOrderService {

    @Autowired private CSVReaderUtil csvReaderUtil;
    @Autowired private CSVWriterUtil csvWriterUtil;
    @Autowired private DataPathConfig pathConfig;
    @Autowired private StockLogService stockLogService;
    @Autowired private MaterialService materialService;

    public List<PurchaseOrder> getAllPOs() {
        List<PurchaseOrder> approved = readApprovedPOs();
        List<PurchaseOrder> incoming = readExistingPOs();
        List<PurchaseOrder> merged = new ArrayList<>();
        merged.addAll(incoming);
        merged.addAll(approved);
        return merged.stream()
                .sorted((a, b) -> a.getOrderDate().compareTo(b.getOrderDate()))
                .collect(Collectors.toList());
    }

    public List<PurchaseOrder> getPOsByMaterial(int materialId) {
        return getAllPOs().stream()
                .filter(p -> p.getMaterialId() == materialId)
                .collect(Collectors.toList());
    }

    public PurchaseOrder approvePO(PurchaseOrder po) {
        if (po.getOrderQty() <= 0) {
            throw new IllegalArgumentException("PO quantity must be greater than zero.");
        }
        if (po.getDeliveryDate() == null || po.getDeliveryDate().isEmpty()) {
            throw new IllegalArgumentException("Delivery date is required for approved PO.");
        }
        int nextId = csvReaderUtil.getNextId(pathConfig.getPurchaseOrdersPath(), 0);
        po.setPoId(nextId);
        po.setStatus("ORDERED");
        po.setArrivalStatus("IN_TRANSIT");
        csvWriterUtil.appendRow(pathConfig.getPurchaseOrdersPath(), new String[]{
                String.valueOf(po.getPoId()),
                String.valueOf(po.getMaterialId()),
                String.valueOf(po.getOrderQty()),
                po.getOrderDate(),
                po.getDeliveryDate(),
                po.getStatus(),
                po.getArrivalStatus()
        });
        stockLogService.recordPO(po.getPoId(), po.getMaterialId(), po.getOrderDate());
        return po;
    }

    public String receiveGoods(int poId) {
        List<String[]> rows = csvReaderUtil.readAll(pathConfig.getPurchaseOrdersPath());
        Optional<String[]> match = rows.stream()
                .filter(row -> row.length >= 7)
                .filter(row -> {
                    try {
                        return Integer.parseInt(row[0].trim()) == poId;
                    } catch (NumberFormatException e) {
                        return false;
                    }
                })
                .findFirst();
        if (match.isEmpty()) {
            throw new RuntimeException("PO not found: " + poId);
        }

        String[] row = match.get();
        String currentArrivalStatus = row[6].trim();
        if ("RECEIVED".equalsIgnoreCase(currentArrivalStatus)) {
            throw new RuntimeException("PO already received: " + poId);
        }

        int materialId;
        int orderQty;
        try {
            materialId = Integer.parseInt(row[1].trim());
            orderQty = Integer.parseInt(row[2].trim());
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid PO data for PO " + poId);
        }

        materialService.getMaterialById(materialId)
                .orElseThrow(() -> new RuntimeException("Material not found: " + materialId));

        if (!materialService.adjustStock(materialId, orderQty)) {
            throw new RuntimeException("Unable to update stock for material " + materialId);
        }

        row[6] = "RECEIVED";
        csvWriterUtil.writeAll(pathConfig.getPurchaseOrdersPath(), csvReaderUtil.readHeader(pathConfig.getPurchaseOrdersPath()), rows);
        stockLogService.addStockLog(materialId, orderQty, 0, "GRN", poId);

        return "Goods received for PO " + poId + " (material " + materialId + ", qty " + orderQty + ")";
    }

    private List<PurchaseOrder> readApprovedPOs() {
        List<String[]> rows = csvReaderUtil.readAll(pathConfig.getPurchaseOrdersPath());
        List<PurchaseOrder> pos = new ArrayList<>();
        for (String[] row : rows) {
            if (row.length < 7) {
                continue;
            }
            try {
                pos.add(parseApprovedPO(row));
            } catch (Exception ignored) {
            }
        }
        return pos;
    }

    private List<PurchaseOrder> readExistingPOs() {
        List<String[]> rows = csvReaderUtil.readAll(pathConfig.getExistingPOPath());
        List<PurchaseOrder> pos = new ArrayList<>();
        for (String[] row : rows) {
            if (row.length < 7) {
                continue;
            }
            try {
                pos.add(parseExistingPO(row));
            } catch (Exception ignored) {
            }
        }
        return pos;
    }

    private PurchaseOrder parseApprovedPO(String[] row) {
        return new PurchaseOrder(
                Integer.parseInt(row[0].trim()),
                Integer.parseInt(row[1].trim()),
                Integer.parseInt(row[2].trim()),
                row[3].trim(),
                row[4].trim(),
                row[5].trim(),
                row[6].trim(),
                "APPROVED"
        );
    }

    private PurchaseOrder parseExistingPO(String[] row) {
        int receivedQty = Integer.parseInt(row[3].trim());
        String arrivalStatus = receivedQty > 0 ? "PARTIAL" : "PENDING";
        return new PurchaseOrder(
                Integer.parseInt(row[0].trim()),
                Integer.parseInt(row[1].trim()),
                Integer.parseInt(row[2].trim()),
                row[4].trim(),
                row[5].trim(),
                row[6].trim(),
                arrivalStatus,
                "INCOMING"
        );
    }

    private PurchaseOrder parsePO(String[] row) {
        return parseApprovedPO(row);
    }
}
