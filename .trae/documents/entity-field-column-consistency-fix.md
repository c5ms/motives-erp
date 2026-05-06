# 实体字段名和列名一致性修复计划

## 一、修复原则

### 1.1 字段命名规范
- **至少使用2个单词**：避免模糊和命名冲突（如 `order` → `purchaseOrder`）
- **字段名与类型名一致**：字段名应与类型名保持一致（如 `PurchaseOrder purchaseOrder`）
- **列名规范**：`{字段名snake_case}_id`（如 `purchase_order_id`）

### 1.2 修复范围
- **领域层（Domain）**：实体字段名和列名
- **应用层（Application）**：DTO/VO/Query/Command 的字段名和 Schema 描述
- **前端（UI）**：TypeScript DTO 的字段名
- **前端（GUI）**：Vue 组件中的字段访问

## 二、问题分类

### 2.1 PurchaseOrder contract 字段（9个文件）

| 实体 | 当前字段名 | 当前列名 | 修改后字段名 | 修改后列名 |
|------|-----------|---------|------------|-----------|
| BulkMaterialCost | contract | contract_id | purchaseOrder | purchase_order_id |
| MaterialIntercompanyLedger | contract | contract_id | purchaseOrder | purchase_order_id |
| MaterialInboundLedger | contract | contract_id | purchaseOrder | purchase_order_id |
| MaterialReceipt | order | order_id | purchaseOrder | purchase_order_id |
| PurchaseOrderEntry | order | order_id | purchaseOrder | purchase_order_id |
| MaterialShipment | contract | contract_id | purchaseOrder | purchase_order_id |
| PurchaseOrderFee | order | order_id | purchaseOrder | purchase_order_id |
| PurchaseSchedule | order | order_id | purchaseOrder | purchase_order_id |
| PurchaseSettlement | contract | contract_id | purchaseOrder | purchase_order_id |

### 2.2 PurchaseOrderEntry contractEntry 字段（2个文件）

| 实体 | 当前字段名 | 当前列名 | 修改后字段名 | 修改后列名 |
|------|-----------|---------|------------|-----------|
| MaterialBatch | contractEntry | contract_entry_id | purchaseOrderEntry | purchase_order_entry_id |
| PurchaseSchedule | orderEntry | order_entry_id | purchaseOrderEntry | purchase_order_entry_id |

### 2.3 PurchaseSettlement settlement 列名（5个文件）

| 实体 | 当前字段名 | 当前列名 | 修改后列名 |
|------|-----------|---------|-----------|
| BulkMaterialCost | settlement | settlement_id | purchase_settlement_id |
| MaterialInboundLedger | settlement | settlement_id | purchase_settlement_id |
| MaterialReceipt | settlement | settlement_id | purchase_settlement_id |
| MaterialBatch | settlement | settlement_id | purchase_settlement_id |
| PurchaseSettlementFee | settlement | settlement_id | purchase_settlement_id |

### 2.4 ProductionSchedule schedule 字段（4个文件）

| 实体 | 当前字段名 | 当前列名 | 修改后字段名 | 修改后列名 |
|------|-----------|---------|------------|-----------|
| ProductionReport | schedule | schedule_id | productionSchedule | production_schedule_id |
| ProductionMaterialRequest | schedule | schedule_id | productionSchedule | production_schedule_id |
| ProductionContractFee | schedule | schedule_id | productionSchedule | production_schedule_id |
| ProductionScheduleItem | schedule | schedule_id | productionSchedule | production_schedule_id |

### 2.5 ProductionSettlement settlement 列名（1个文件）

| 实体 | 当前字段名 | 当前列名 | 修改后列名 |
|------|-----------|---------|-----------|
| ProductionSettlementFee | settlement | settlement_id | production_settlement_id |

### 2.6 DeliveryBookingSettlement settlement 列名（2个文件）

| 实体 | 当前字段名 | 当前列名 | 修改后列名 |
|------|-----------|---------|-----------|
| DeliveryBookingSettlementFee | settlement | settlement_id | delivery_booking_settlement_id |
| DeliveryBookingFee | settlement | settlement_id | delivery_booking_settlement_id |

## 三、执行步骤

### 步骤 1：修复领域层实体字段（18个文件）
- 修改字段名和列名

### 步骤 2：修复应用层 Model（DTO/VO/Query/Command）
- 修改字段名和 Schema 描述
- 影响文件：
  - `PurchaseOrderEntryDto.java`
  - `PurchaseOrderFeeDto.java`
  - `PurchaseSettlementDto.java`
  - `MaterialReceiptDto.java`
  - `MaterialBatchDto.java`
  - `ProductionReportDto.java`
  - `ProductionScheduleDto.java`
  - 其他相关 DTO

### 步骤 3：修复应用层 Converter
- 修改字段访问代码
- 影响文件：
  - `PurchaseOrderConverter.java`
  - `PurchaseOrderFeeConverter.java`
  - `PurchaseSettlementConverter.java`
  - `MaterialReceiptConverter.java`
  - `MaterialBatchConverter.java`
  - `ProductionReportConverter.java`
  - `ProductionScheduleConverter.java`
  - 其他相关 Converter

### 步骤 4：修复应用层 Service/Manager
- 修改字段访问代码
- 影响文件：
  - `PurchaseOrderService.java`
  - `MaterialReceiptService.java`
  - `PurchaseSettlementService.java`
  - `ProductionReportService.java`
  - `ProductionScheduleService.java`
  - 其他相关 Service/Manager

### 步骤 5：修复前端 DTO（TypeScript）
- 修改字段名
- 影响文件：
  - `PurchaseOrderEntryDto.ts`
  - `PurchaseOrderFeeDto.ts`
  - `PurchaseSettlementDto.ts`
  - `MaterialReceiptDto.ts`
  - `MaterialBatchDto.ts`
  - `ProductionReportDto.ts`
  - `ProductionScheduleDto.ts`
  - 其他相关 DTO

### 步骤 6：修复前端 Vue 组件
- 修改字段访问代码
- 影响文件：
  - `PurchaseOrderEdit.vue`
  - `MaterialReceiptEdit.vue`
  - `PurchaseSettlementEdit.vue`
  - `ProductionReportEdit.vue`
  - `ProductionScheduleEdit.vue`
  - 其他相关 Vue 组件

### 步骤 7：创建数据库迁移脚本
- 重命名所有外键列

### 步骤 8：验证编译
- 执行后端编译测试
- 执行前端类型检查

## 四、数据库迁移脚本

```sql
-- 1. PurchaseOrder 外键列重命名
ALTER TABLE bulk_material_cost CHANGE COLUMN contract_id purchase_order_id BIGINT NULL;
ALTER TABLE material_intercompany_ledger CHANGE COLUMN contract_id purchase_order_id BIGINT NULL;
ALTER TABLE material_inbound_ledger CHANGE COLUMN contract_id purchase_order_id BIGINT NULL;
ALTER TABLE material_receipt CHANGE COLUMN order_id purchase_order_id BIGINT NULL;
ALTER TABLE purchase_order_entry CHANGE COLUMN order_id purchase_order_id BIGINT NULL;
ALTER TABLE material_shipment CHANGE COLUMN contract_id purchase_order_id BIGINT NULL;
ALTER TABLE purchase_order_fee CHANGE COLUMN order_id purchase_order_id BIGINT NULL;
ALTER TABLE purchase_schedule CHANGE COLUMN order_id purchase_order_id BIGINT NULL;
ALTER TABLE purchase_settlement CHANGE COLUMN contract_id purchase_order_id BIGINT NULL;

-- 2. PurchaseOrderEntry 外键列重命名
ALTER TABLE material_batch CHANGE COLUMN contract_entry_id purchase_order_entry_id BIGINT NULL;
ALTER TABLE purchase_schedule CHANGE COLUMN order_entry_id purchase_order_entry_id BIGINT NULL;

-- 3. PurchaseSettlement 外键列重命名
ALTER TABLE bulk_material_cost CHANGE COLUMN settlement_id purchase_settlement_id BIGINT NULL;
ALTER TABLE material_inbound_ledger CHANGE COLUMN settlement_id purchase_settlement_id BIGINT NULL;
ALTER TABLE material_receipt CHANGE COLUMN settlement_id purchase_settlement_id BIGINT NULL;
ALTER TABLE material_batch CHANGE COLUMN settlement_id purchase_settlement_id BIGINT NULL;
ALTER TABLE purchase_settlement_fee CHANGE COLUMN settlement_id purchase_settlement_id BIGINT NULL;

-- 4. ProductionSchedule 外键列重命名
ALTER TABLE production_report CHANGE COLUMN schedule_id production_schedule_id BIGINT NULL;
ALTER TABLE production_material_request CHANGE COLUMN schedule_id production_schedule_id BIGINT NULL;
ALTER TABLE production_contract_fee CHANGE COLUMN schedule_id production_schedule_id BIGINT NULL;
ALTER TABLE production_schedule_item CHANGE COLUMN schedule_id production_schedule_id BIGINT NULL;

-- 5. ProductionSettlement 外键列重命名
ALTER TABLE production_settlement_fee CHANGE COLUMN settlement_id production_settlement_id BIGINT NULL;

-- 6. DeliveryBookingSettlement 外键列重命名
ALTER TABLE delivery_booking_settlement_fee CHANGE COLUMN settlement_id delivery_booking_settlement_id BIGINT NULL;
ALTER TABLE delivery_booking_fee CHANGE COLUMN settlement_id delivery_booking_settlement_id BIGINT NULL;
```

## 五、影响范围

### 5.1 领域层（Domain）- 18个文件
- `domain.bulk.cost.BulkMaterialCost`
- `domain.financial.material.MaterialIntercompanyLedger`
- `domain.financial.material.MaterialInboundLedger`
- `domain.material.receive.MaterialReceipt`
- `domain.material.receive.MaterialBatch`
- `domain.material.purchase.PurchaseOrderEntry`
- `domain.material.purchase.PurchaseOrderFee`
- `domain.material.purchase.PurchaseSchedule`
- `domain.material.shipment.MaterialShipment`
- `domain.financial.settlement.PurchaseSettlement`
- `domain.financial.settlement.PurchaseSettlementFee`
- `domain.production.report.ProductionReport`
- `domain.production.material.ProductionMaterialRequest`
- `domain.production.schedule.ProductionContractFee`
- `domain.production.schedule.ProductionScheduleItem`
- `domain.financial.settlement.ProductionSettlementFee`
- `domain.financial.settlement.DeliveryBookingSettlementFee`
- `domain.delivery.booking.DeliveryBookingFee`

### 5.2 应用层（Application）
- DTO/VO/Query/Command：约 15-20 个文件
- Converter：约 10-15 个文件
- Service/Manager：约 10-15 个文件

### 5.3 前端（UI）
- TypeScript DTO：约 15-20 个文件
- Vue 组件：约 20-30 个文件

## 六、注意事项

1. **字段命名规范**：至少使用2个单词，避免模糊和命名冲突
2. **保持一致性**：字段名与类型名保持一致
3. **数据库迁移**：确保迁移脚本正确执行
4. **代码修复**：确保所有访问这些字段的代码都已修复
5. **前后端同步**：确保前后端 DTO 字段名保持一致
