package com.inventory.service;

import com.inventory.model.Material;
import com.inventory.model.POPreview;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Service
public class MrpService {

    @Autowired private MaterialService materialService;
    @Autowired private CustomerOrderService customerOrderService;
    @Autowired private ExistingPOService existingPOService;

    public POPreview generatePOPreview(int materialId) {
        Optional<Material> matOpt = materialService.getMaterialById(materialId);
        if (matOpt.isEmpty()) {
            throw new RuntimeException("Material not found: " + materialId);
        }

        Material mat = matOpt.get();
        int demand = customerOrderService.getTotalDemand(materialId);
        int currentStock = mat.getCurrentStock();
        int incomingStock = existingPOService.getIncomingStock(materialId);
        int safetyStock = mat.getSafetyStock();
        int maxStock = mat.getMaxStock();
        int leadTime = mat.getLeadTime();
        int moq = mat.getMoq();

        // MRP Formula: PO Qty = (Demand + Safety Stock) - (Current Stock + Incoming Stock)
        int rawQty = (demand + safetyStock) - (currentStock + incomingStock);

        // If result < 0, set to 0
        int poQty = Math.max(0, rawQty);

        // Apply MOQ (minimum order quantity)
        if (poQty > 0 && poQty < moq) {
            poQty = moq;
        }

        // Avoid overstock: cap at (maxStock - currentStock - incomingStock)
        int headroom = maxStock - currentStock - incomingStock;
        if (headroom > 0 && poQty > headroom) {
            poQty = headroom;
        } else if (headroom <= 0) {
            poQty = 0;
        }

        // Suggested delivery date = today + lead_time
        LocalDate deliveryDate = LocalDate.now().plusDays(leadTime);

        POPreview preview = new POPreview();
        preview.setMaterialId(materialId);
        preview.setMaterialName(mat.getMaterialName());
        preview.setCalculatedQty(poQty);
        preview.setSuggestedDeliveryDate(deliveryDate.toString());
        preview.setCurrentStock(currentStock);
        preview.setDemand(demand);
        preview.setIncomingStock(incomingStock);
        preview.setSafetyStock(safetyStock);

        return preview;
    }
}
