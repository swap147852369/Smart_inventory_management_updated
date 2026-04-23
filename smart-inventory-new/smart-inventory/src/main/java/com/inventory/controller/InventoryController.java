package com.inventory.controller;

import com.inventory.model.*;
import com.inventory.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class InventoryController {

    @Autowired private MaterialService materialService;
    @Autowired private CustomerOrderService customerOrderService;
    @Autowired private PurchaseOrderService purchaseOrderService;
    @Autowired private ExistingPOService existingPOService;
    @Autowired private MrpService mrpService;
    @Autowired private AlertService alertService;
    @Autowired private SimulationService simulationService;
    @Autowired private StockLogService stockLogService;

    // ─── MATERIALS ───────────────────────────────────────────────────
    @GetMapping("/materials")
    public ResponseEntity<List<Material>> getMaterials() {
        return ResponseEntity.ok(materialService.getAllMaterials());
    }

    @GetMapping("/materials/critical-lowest")
    public ResponseEntity<Object> getLowestCriticalMaterial() {
        Object response = materialService.getLowestCriticalMaterial()
                .map(alert -> (Object) alert)
                .orElseGet(Collections::emptyMap);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/add-stock")
    public ResponseEntity<Map<String, Object>> addStock(@RequestBody Map<String, Integer> body) {
        int materialId = body.get("material_id");
        int quantity   = body.get("quantity");
        boolean ok = materialService.addStock(materialId, quantity);
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", ok);
        resp.put("message", ok ? "Stock updated successfully" : "Material not found");
        return ResponseEntity.ok(resp);
    }

    // ─── CUSTOMER ORDERS ─────────────────────────────────────────────
    @GetMapping("/orders")
    public ResponseEntity<List<CustomerOrder>> getOrders() {
        return ResponseEntity.ok(customerOrderService.getAllOrders());
    }

    @PostMapping("/add-order")
    public ResponseEntity<CustomerOrder> addOrder(@RequestBody CustomerOrder order) {
        if (order.getOrderDate() == null || order.getOrderDate().isEmpty()) {
            order.setOrderDate(LocalDate.now().toString());
        }
        return ResponseEntity.ok(customerOrderService.addOrder(order));
    }

    // ─── EXISTING POs ─────────────────────────────────────────────────
    @GetMapping("/existing-po")
    public ResponseEntity<List<ExistingPO>> getExistingPOs() {
        return ResponseEntity.ok(existingPOService.getAllExistingPOs());
    }

    // ─── PO GENERATOR ────────────────────────────────────────────────
    @GetMapping("/generate-po/{materialId}")
    public ResponseEntity<?> generatePO(@PathVariable int materialId) {
        try {
            POPreview preview = mrpService.generatePOPreview(materialId);
            return ResponseEntity.ok(preview);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/approve-po")
    public ResponseEntity<?> approvePO(@RequestBody PurchaseOrder po) {
        try {
            if (po.getOrderDate() == null || po.getOrderDate().isEmpty()) {
                po.setOrderDate(LocalDate.now().toString());
            }
            if (po.getDeliveryDate() == null || po.getDeliveryDate().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Delivery date is required for approved PO."));
            }
            if (po.getOrderQty() <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "Order quantity must be greater than zero."));
            }
            PurchaseOrder saved = purchaseOrderService.approvePO(po);
            stockLogService.recordPO(saved.getPoId(), saved.getMaterialId(), saved.getOrderDate());
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/receive-goods/{poId}")
    public ResponseEntity<?> receiveGoods(@PathVariable int poId) {
        try {
            String message = purchaseOrderService.receiveGoods(poId);
            return ResponseEntity.ok(Map.of("success", true, "message", message));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/receive-goods")
    public ResponseEntity<?> receiveGoodsLegacy(@RequestBody Map<String, Object> body) {
        try {
            int poId = ((Number) body.get("po_id")).intValue();
            int materialId = ((Number) body.get("material_id")).intValue();
            int quantity = ((Number) body.get("quantity")).intValue();
            String date = body.get("date") != null ? body.get("date").toString() : LocalDate.now().toString();
            if (!materialService.getMaterialById(materialId).isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Material not found: " + materialId));
            }
            stockLogService.recordGRN(poId, materialId, date, quantity);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping({"/stock-log/{materialId}", "/stocklog/{materialId}", "/stock_log/{materialId}"})
    public ResponseEntity<List<StockLog>> getStockLog(@PathVariable int materialId) {
        return ResponseEntity.ok(stockLogService.getStockLogs(materialId));
    }

    // ─── PO HISTORY ───────────────────────────────────────────────────
    @GetMapping("/po-history/{materialId}")
    public ResponseEntity<List<PurchaseOrder>> getPOHistory(@PathVariable int materialId) {
        return ResponseEntity.ok(purchaseOrderService.getPOsByMaterial(materialId));
    }

    @GetMapping("/po-history")
    public ResponseEntity<List<PurchaseOrder>> getAllPOHistory() {
        return ResponseEntity.ok(purchaseOrderService.getAllPOs());
    }

    // ─── SIMULATION ───────────────────────────────────────────────────
    @GetMapping("/simulate/{materialId}")
    public ResponseEntity<?> simulate(@PathVariable int materialId) {
        try {
            return ResponseEntity.ok(simulationService.simulate(materialId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ─── ALERTS ───────────────────────────────────────────────────────
    @GetMapping("/alerts/{materialId}")
    public ResponseEntity<List<Alert>> getAlerts(@PathVariable int materialId) {
        return ResponseEntity.ok(alertService.getAlertsForMaterial(materialId));
    }

    @GetMapping("/alerts")
    public ResponseEntity<List<Alert>> getAllAlerts() {
        return ResponseEntity.ok(alertService.getAllAlerts());
    }

    // ─── DASHBOARD SUMMARY ────────────────────────────────────────────
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        List<Material> materials = materialService.getAllMaterials();
        List<CustomerOrder> orders = customerOrderService.getAllOrders();
        List<PurchaseOrder> pos = purchaseOrderService.getAllPOs();
        List<Alert> alerts = alertService.getAllAlerts();

        long critical = alerts.stream().filter(a -> "CRITICAL".equals(a.getSeverity())).count();

        // Build stock vs demand data for chart
        List<Map<String, Object>> chartData = new ArrayList<>();
        for (Material m : materials) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("name", m.getMaterialName());
            entry.put("stock", m.getCurrentStock());
            entry.put("demand", customerOrderService.getTotalDemand(m.getMaterialId()));
            entry.put("reorderLevel", m.getReorderLevel());
            chartData.add(entry);
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("totalMaterials", materials.size());
        resp.put("totalOrders", orders.size());
        resp.put("totalPO", pos.size());
        resp.put("criticalItems", critical);
        resp.put("alerts", alerts);
        resp.put("chartData", chartData);
        resp.put("materials", materials);
        return ResponseEntity.ok(resp);
    }
}
