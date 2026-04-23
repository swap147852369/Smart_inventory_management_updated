package com.inventory.service;

import com.inventory.model.ExistingPO;
import com.inventory.model.Material;
import com.inventory.model.SimulationResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SimulationService {

    @Autowired private MaterialService materialService;
    @Autowired private ExistingPOService existingPOService;

    public SimulationResult simulate(int materialId) {
        Optional<Material> matOpt = materialService.getMaterialById(materialId);
        if (matOpt.isEmpty()) throw new RuntimeException("Material not found: " + materialId);

        Material mat = matOpt.get();
        List<ExistingPO> existingPOs = existingPOService.getByMaterial(materialId);
        int stock = mat.getCurrentStock();
        int daily = mat.getDailyConsumption();

        SimulationResult result = new SimulationResult();
        result.setMaterialId(materialId);
        result.setMaterialName(mat.getMaterialName());

        List<SimulationResult.DayStock> forecast = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = 1; i <= 5; i++) {
            LocalDate day = today.plusDays(i);
            String dayStr = day.toString();

            // Reduce by daily consumption
            stock = Math.max(0, stock - daily);
            String note = "";

            // Add incoming stock if delivery expected on this day
            for (ExistingPO po : existingPOs) {
                if (!"RECEIVED".equalsIgnoreCase(po.getStatus())
                        && dayStr.equals(po.getExpectedDeliveryDate())) {
                    int incoming = po.getOrderQty() - po.getReceivedQty();
                    stock += incoming;
                    note = "Incoming: +" + incoming + " (PO #" + po.getPoId() + ")";
                }
            }

            if (note.isEmpty()) {
                if (stock <= 0) note = "⚠ Critical: Stock depleted";
                else if (stock < mat.getReorderLevel()) note = "⚠ Below reorder level";
            }

            forecast.add(new SimulationResult.DayStock(dayStr, stock, note));
        }

        result.setForecast(forecast);
        return result;
    }
}
