# 🏭 Smart Inventory Management System
### SAP MM Inspired · Spring Boot · CSV · Bootstrap · Chart.js

---

## 📌 Overview

A production-ready **Smart Inventory Management System** built with Java Spring Boot and a clean Bootstrap frontend. Inspired by SAP MM module, it provides:

- **MRP-based PO Generation** (Material Requirements Planning)
- **Approval Workflow** for Purchase Orders
- **5-Day Stock Simulation**
- **Real-time Alert System**
- **Dashboard Analytics** with Charts

---

## 🛠️ Tech Stack

| Layer     | Technology                         |
|-----------|------------------------------------|
| Backend   | Java 17, Spring Boot 3.2, Maven    |
| CSV       | OpenCSV 5.9                        |
| Frontend  | HTML5, Bootstrap 5.3, Chart.js 4.4 |
| Storage   | CSV files (no database required)   |

---

## 📁 Project Structure

```
smart-inventory/
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/com/inventory/
        │   ├── SmartInventoryApplication.java
        │   ├── controller/
        │   │   └── InventoryController.java
        │   ├── service/
        │   │   ├── MrpService.java
        │   │   ├── MaterialService.java
        │   │   ├── CustomerOrderService.java
        │   │   ├── PurchaseOrderService.java
        │   │   ├── ExistingPOService.java
        │   │   ├── AlertService.java
        │   │   └── SimulationService.java
        │   ├── model/
        │   │   ├── Material.java
        │   │   ├── CustomerOrder.java
        │   │   ├── PurchaseOrder.java
        │   │   ├── ExistingPO.java
        │   │   ├── POPreview.java
        │   │   ├── Alert.java
        │   │   └── SimulationResult.java
        │   └── util/
        │       ├── CsvUtil.java
        │       └── DataPathConfig.java
        └── resources/
            ├── application.properties
            ├── data/
            │   ├── materials_final.csv
            │   ├── customer_orders_final.csv
            │   ├── purchase_orders_final.csv
            │   ├── purchase_orders_existing_final.csv
            │   └── purchase_requisition_final.csv
            └── static/
                ├── index.html
                ├── css/
                │   └── style.css
                └── js/
                    ├── api.js
                    ├── app.js
                    └── pages/
                        ├── dashboard.js
                        ├── materials.js
                        ├── orders.js
                        ├── existing-po.js
                        ├── po-generator.js
                        └── po-history.js
```

---

## 🚀 How to Run

### Prerequisites
- **Java 17+** — [Download JDK](https://adoptium.net/)
- **Maven 3.8+** — [Download Maven](https://maven.apache.org/download.cgi)

### Steps

```bash
# 1. Clone / extract the project
cd smart-inventory

# 2. Build the project
mvn clean install

# 3. Run the application
mvn spring-boot:run
```

### Access the Application

Open your browser at: **http://localhost:8080**

---

## 📊 REST API Reference

| Method | Endpoint                     | Description                      |
|--------|------------------------------|----------------------------------|
| GET    | `/api/materials`             | Get all materials                |
| POST   | `/api/add-stock`             | Add stock for a material         |
| GET    | `/api/orders`                | Get all customer orders          |
| POST   | `/api/add-order`             | Add a new customer order         |
| GET    | `/api/existing-po`           | Get all existing POs             |
| GET    | `/api/generate-po/{id}`      | Run MRP and generate PO preview  |
| POST   | `/api/approve-po`            | Approve and save a PO            |
| GET    | `/api/po-history`            | Get all PO history               |
| GET    | `/api/po-history/{id}`       | Get PO history for material      |
| GET    | `/api/simulate/{id}`         | 5-day stock simulation           |
| GET    | `/api/alerts`                | Get all alerts                   |
| GET    | `/api/alerts/{id}`           | Get alerts for a material        |
| GET    | `/api/dashboard`             | Dashboard summary + chart data   |

---

## 🧠 MRP Logic

```
PO Quantity = (Demand + Safety Stock) - (Current Stock + Incoming Stock)
```

- **Demand** = Sum of open customer orders for the material
- **Safety Stock** = Buffer stock from materials master
- **Current Stock** = Current inventory level
- **Incoming Stock** = Unreceived quantity from existing POs

**Rules:**
- If result < 0 → set to 0 (no over-ordering)
- Apply MOQ (Minimum Order Quantity) if qty > 0
- Cap at Max Stock to avoid overstock

---

## 🔔 Alert Types

| Alert           | Trigger Condition                            | Severity |
|-----------------|----------------------------------------------|----------|
| 🔴 CRITICAL      | Stock ≤ 0                                    | CRITICAL |
| ⚠️ LOW_STOCK     | Stock < Reorder Level                        | WARNING  |
| 📦 SHORTAGE      | Demand > Current Stock + Incoming            | HIGH     |
| ⏳ DELIVERY_DELAY | PO delivery date > Customer order deadline  | WARNING  |

---

## 📄 CSV File Schemas

### materials_final.csv
```
material_id, material_name, current_stock, reorder_level, max_stock, lead_time, safety_stock, moq, daily_consumption
```

### customer_orders_final.csv
```
order_id, material_id, quantity, order_date, order_deadline, status
```

### purchase_orders_final.csv (PO History)
```
po_id, material_id, order_qty, order_date, delivery_date, status, arrival_status
```

### purchase_orders_existing_final.csv
```
po_id, material_id, order_qty, received_qty, order_date, expected_delivery_date, status
```

---

## 🌐 Frontend Pages

| Page         | Description                                          |
|--------------|------------------------------------------------------|
| Dashboard    | Summary cards, stock vs demand chart, alerts         |
| Materials    | Materials table with stock bar, add stock form       |
| Orders       | Customer orders table, add order form                |
| Existing PO  | In-progress POs with delivery progress bars          |
| PO Generator | MRP engine, PO preview, approve/cancel, simulation   |
| PO History   | All approved POs with filter by material             |

---

## 💡 Tips

- **To test MRP**: Add a customer order for material 101 then click Generate PO on the PO Generator page
- **CSV files are live** — all changes persist between application restarts
- **Port conflict?** Change `server.port` in `application.properties`

---

## 🏗️ Built With

- Spring Boot 3.2
- OpenCSV 5.9
- Bootstrap 5.3
- Chart.js 4.4
- Bootstrap Icons 1.11
