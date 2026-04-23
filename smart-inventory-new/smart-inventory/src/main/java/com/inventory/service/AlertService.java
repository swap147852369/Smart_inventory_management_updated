package com.inventory.service;

import com.inventory.model.Alert;
import com.inventory.model.CustomerOrder;
import com.inventory.model.ExistingPO;
import com.inventory.model.Material;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AlertService {

    @Autowired private MaterialService materialService;
    @Autowired private CustomerOrderService customerOrderService;
    @Autowired private ExistingPOService existingPOService;

    public List<Alert> getAlertsForMaterial(int materialId) {
        List<Alert> alerts = new ArrayList<>();
        Optional<Material> matOpt = materialService.getMaterialById(materialId);
        if (matOpt.isEmpty()) return alerts;

        Material mat = matOpt.get();
        int stock = mat.getCurrentStock();
        int incoming = existingPOService.getIncomingStock(materialId);
        int demand = customerOrderService.getTotalDemand(materialId);

        // CRITICAL: stock <= 0
        if (stock <= 0) {
            alerts.add(new Alert(materialId, mat.getMaterialName(), "CRITICAL",
                    "Stock is zero or negative for " + mat.getMaterialName(), "CRITICAL"));
        }
        // LOW STOCK: stock < reorder level
        else if (stock < mat.getReorderLevel()) {
            alerts.add(new Alert(materialId, mat.getMaterialName(), "LOW_STOCK",
                    "Stock (" + stock + ") below reorder level (" + mat.getReorderLevel() + ")", "WARNING"));
        }

        // SHORTAGE: demand > stock + incoming
        if (demand > (stock + incoming)) {
            alerts.add(new Alert(materialId, mat.getMaterialName(), "SHORTAGE",
                    "Demand (" + demand + ") exceeds available stock + incoming (" + (stock + incoming) + ")", "HIGH"));
        }

        // DELIVERY DELAY: check existing POs
        List<CustomerOrder> orders = customerOrderService.getOrdersByMaterial(materialId);
        List<ExistingPO> existingPOs = existingPOService.getByMaterial(materialId);

        String earliestDeadline = orders.stream()
                .map(CustomerOrder::getOrderDeadline)
                .sorted()
                .findFirst()
                .orElse(null);

        for (ExistingPO po : existingPOs) {
            if (earliestDeadline != null && !"RECEIVED".equalsIgnoreCase(po.getStatus())) {
                if (po.getExpectedDeliveryDate().compareTo(earliestDeadline) > 0) {
                    alerts.add(new Alert(materialId, mat.getMaterialName(), "DELIVERY_DELAY",
                            "PO #" + po.getPoId() + " delivery (" + po.getExpectedDeliveryDate()
                                    + ") is after order deadline (" + earliestDeadline + ")", "WARNING"));
                    break;
                }
            }
        }

        return alerts;
    }

    public List<Alert> getAllAlerts() {
        List<Alert> all = new ArrayList<>();
        for (Material mat : materialService.getAllMaterials()) {
            all.addAll(getAlertsForMaterial(mat.getMaterialId()));
        }
        return all;
    }
}
