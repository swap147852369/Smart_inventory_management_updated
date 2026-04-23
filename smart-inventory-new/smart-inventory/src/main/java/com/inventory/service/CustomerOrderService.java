package com.inventory.service;

import com.inventory.model.CustomerOrder;
import com.inventory.service.StockLogService;
import com.inventory.util.CsvUtil;
import com.inventory.util.DataPathConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerOrderService {

    @Autowired private CsvUtil csvUtil;
    @Autowired private DataPathConfig pathConfig;
    @Autowired private MaterialService materialService;
    @Autowired private StockLogService stockLogService;

    public List<CustomerOrder> getAllOrders() {
        List<String[]> rows = csvUtil.readAll(pathConfig.getCustomerOrdersPath());
        List<CustomerOrder> orders = new ArrayList<>();
        for (String[] row : rows) {
            try {
                orders.add(parseOrder(row));
            } catch (Exception ignored) {}
        }
        return orders;
    }

    public List<CustomerOrder> getOrdersByMaterial(int materialId) {
        return getAllOrders().stream()
                .filter(o -> o.getMaterialId() == materialId)
                .collect(Collectors.toList());
    }

    public int getTotalDemand(int materialId) {
        return getOrdersByMaterial(materialId).stream()
                .filter(o -> !"DELIVERED".equalsIgnoreCase(o.getStatus()))
                .mapToInt(CustomerOrder::getQuantity)
                .sum();
    }

    public CustomerOrder addOrder(CustomerOrder order) {
        if (order.getQuantity() <= 0) {
            throw new IllegalArgumentException("Order quantity must be greater than zero.");
        }
        if (order.getOrderDate() == null || order.getOrderDate().isEmpty()) {
            order.setOrderDate(LocalDate.now().toString());
        }

        int nextId = csvUtil.getNextId(pathConfig.getCustomerOrdersPath(), 0);
        order.setOrderId(nextId);

        boolean stockAdjusted = materialService.adjustStock(order.getMaterialId(), -order.getQuantity());
        if (!stockAdjusted) {
            throw new RuntimeException("Insufficient stock for material " + order.getMaterialId());
        }

        csvUtil.appendRow(pathConfig.getCustomerOrdersPath(), new String[]{
                String.valueOf(order.getOrderId()),
                String.valueOf(order.getMaterialId()),
                String.valueOf(order.getQuantity()),
                order.getOrderDate(),
                order.getOrderDeadline(),
                order.getStatus() != null ? order.getStatus() : "PENDING"
        });

        stockLogService.recordOrder(order.getOrderId(), order.getMaterialId(), order.getOrderDate(), order.getQuantity());
        return order;
    }

    private CustomerOrder parseOrder(String[] row) {
        return new CustomerOrder(
                Integer.parseInt(row[0].trim()),
                Integer.parseInt(row[1].trim()),
                Integer.parseInt(row[2].trim()),
                row[3].trim(),
                row[4].trim(),
                row[5].trim()
        );
    }
}
