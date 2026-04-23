package com.inventory.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DataPathConfig {

    @Value("${data.path:src/main/resources/data/}")
    private String dataPath;

    public String getMaterialsPath() { return dataPath + "materials_final.csv"; }
    public String getCustomerOrdersPath() { return dataPath + "customer_orders_final.csv"; }
    public String getPurchaseOrdersPath() { return dataPath + "purchase_orders_final.csv"; }
    public String getExistingPOPath() { return dataPath + "purchase_orders_existing_final.csv"; }
    public String getStockLogPath() { return dataPath + "stock_log.csv"; }
    public String getRequisitionPath() { return dataPath + "purchase_requisition_final.csv"; }
}
