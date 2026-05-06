# MaterialPurchaseReceipt 重命名重构计划

## 一、任务概述

将 `MaterialPurchaseReceipt`（物料采购收货）重命名为 `MaterialReceipt`（物料收货），同时引入"批次"概念，将 `MaterialPurchaseReceiptItem` 重命名为 `MaterialBatch`。

### 重命名映射

| 原名称 | 新名称 | 说明 |
|--------|--------|------|
| `MaterialPurchaseReceipt` | `MaterialReceipt` | 物料收货单 |
| `MaterialPurchaseReceiptItem` | `MaterialBatch` | 物料批次 |
| `MaterialPurchaseReceiptDelivery` | `MaterialReceiptDelivery` | 收货发货信息 |
| `MaterialPurchaseReceiptStatus` | `MaterialReceiptStatus` | 收货状态 |
| `MaterialPurchaseReceiptInvoiceStatus` | `InvoiceProgress` | 开票进度（移到core/model） |

### 数据库表名变更

| 原表名 | 新表名 |
|--------|--------|
| `material_purchase_receipt` | `material_receipt` |
| `material_purchase_receipt_item` | `material_batch` |

### 字段名变更

| 实体 | 原字段 | 新字段 |
|------|--------|--------|
| `MaterialBatch` | `receipt` | `materialReceipt` |
| `MaterialBatch` | `receipt_id` | `material_receipt_id` |

### API路径变更

| 原路径 | 新路径 |
|--------|--------|
| `materialPurchaseReceipt.*` | `materialReceipt.*` |

---

## 二、已完成工作

### ✅ 领域层实体重命名（已暂存）

- `MaterialPurchaseReceipt.java` → `MaterialReceipt.java`
- `MaterialPurchaseReceiptItem.java` → `MaterialBatch.java`
- `MaterialPurchaseReceiptItemRepository.java` → `MaterialBatchRepository.java`
- `MaterialPurchaseReceiptDelivery.java` → `MaterialReceiptDelivery.java`
- `MaterialPurchaseReceiptRepository.java` → `MaterialReceiptRepository.java`
- `MaterialPurchaseReceiptStatus.java` → `MaterialReceiptStatus.java`
- `MaterialPurchaseReceiptInvoiceStatus.java` → `InvoiceProgress.java`（移到core/model）

---

## 三、待完成任务清单

### 3.1 后端应用层文件重命名

| 序号 | 原文件路径 | 新文件路径 |
|------|-----------|-----------|
| 1 | `controller/MaterialPurchaseReceiptController.java` | `controller/MaterialReceiptController.java` |
| 2 | `service/MaterialPurchaseReceiptService.java` | `service/MaterialReceiptService.java` |
| 3 | `converter/MaterialPurchaseReceiptConverter.java` | `converter/MaterialReceiptConverter.java` |
| 4 | `converter/MaterialPurchaseReceiptItemConverter.java` | `converter/MaterialBatchConverter.java` |
| 5 | `model/dto/MaterialPurchaseReceiptDto.java` | `model/dto/MaterialReceiptDto.java` |
| 6 | `model/dto/MaterialPurchaseReceiptItemDto.java` | `model/dto/MaterialBatchDto.java` |
| 7 | `model/dto/MaterialPurchaseReceiptItemAddRequest.java` | `model/dto/MaterialBatchAddRequest.java` |
| 8 | `model/vo/MaterialPurchaseReceiptVo.java` | `model/vo/MaterialReceiptVo.java` |
| 9 | `model/vo/MaterialPurchaseReceiptItemVo.java` | `model/vo/MaterialBatchVo.java` |
| 10 | `model/query/MaterialPurchaseReceiptQuery.java` | `model/query/MaterialReceiptQuery.java` |
| 11 | `actions/MaterialPurchaseReceiptAction.java` | `actions/MaterialReceiptAction.java` |
| 12 | `actions/MaterialPurchaseReceiptActionChecker.java` | `actions/MaterialReceiptActionChecker.java` |

### 3.2 后端API路径更新

Controller中的所有API路径需要更新：

| 原路径 | 新路径 |
|--------|--------|
| `materialPurchaseReceipt.save` | `materialReceipt.save` |
| `materialPurchaseReceipt.getById` | `materialReceipt.getById` |
| `materialPurchaseReceipt.delete` | `materialReceipt.delete` |
| `materialPurchaseReceipt.query` | `materialReceipt.query` |
| `materialPurchaseReceipt.search` | `materialReceipt.search` |
| `materialPurchaseReceipt.addItemForPrepareMaterial` | `materialReceipt.addItemForPrepareMaterial` |
| `materialPurchaseReceipt.addItems` | `materialReceipt.addItems` |
| `materialPurchaseReceipt.removeItem` | `materialReceipt.removeItem` |
| `materialPurchaseReceipt.updateItems` | `materialReceipt.updateItems` |
| `materialPurchaseReceipt.submit` | `materialReceipt.submit` |
| `materialPurchaseReceipt.revoke` | `materialReceipt.revoke` |
| `materialPurchaseReceipt.listAvailableProductionMaterialRequests` | `materialReceipt.listAvailableProductionMaterialRequests` |
| `materialPurchaseReceipt.saveDeliveryInfos` | `materialReceipt.saveDeliveryInfos` |

### 3.3 后端引用更新（修改文件内容）

需要更新以下文件中的类名引用和import语句：

**Controller层**（3个文件）：
- `MaterialPurchaseSettlementController.java`
- `DeliveryRequestController.java`
- `ProductionMaterialRequestController.java`

**Service层**（7个文件）：
- `MaterialPurchaseSettlementService.java`
- `DeliveryRequestService.java`
- `DeliveryBookingService.java`
- `InvoiceMatchRequestService.java`
- `ProductionMaterialRequestService.java`
- `GarmentInvoiceCounterpartService.java`
- `BulkShipmentCostService.java`

**Converter层**（17个文件）：
- `InvoiceConverter.java`
- `InvoiceMatchRequestConverter.java`
- `MaterialShipmentConverter.java`
- `MaterialPurchaseSettlementConverter.java`
- `MaterialPurchaseSettlementFeeConverter.java`
- `PaymentRequestConverter.java`
- `MaterialInboundLedgerConverter.java`
- `MaterialIntercompanyLedgerConverter.java`
- `BulkMaterialCostFreightConverter.java`
- `BulkShipmentCostConverter.java`
- `GarmentInvoiceCounterpartConverter.java`
- `MaterialRegisterOrderConverter.java`
- `MaterialRequestConverter.java`
- `ProductionMaterialRequestConverter.java`
- `ProductionScheduleConverter.java`
- `StockCollateOrderConverter.java`
- `VasBomConverter.java`

**Manager层**（11个文件）：
- `FinancialManager.java`
- `StockManager.java`
- `CostManager.java`
- `LedgerManager.java`
- `MaterialCalculator.java`
- `PriceCalculator.java`
- `ProductionManager.java`
- `ProfitManager.java`
- `PurchaseManager.java`
- `ShipmentValidator.java`
- `support/BulkCostCalculator.java`

**DTO/VO/Query层**（11个文件）：
- `BulkMaterialCostDto.java`
- `InvoiceMatchRequestDto.java`
- `MaterialInboundLedgerDto.java`
- `MaterialInboundLedgerTransactionDto.java`
- `MaterialIntercompanyLedgerDto.java`
- `MaterialShipmentDto.java`
- `MaterialPurchaseSettlementDto.java`
- `MaterialPurchaseSettlementFeeDto.java`
- `MaterialPurchaseSettlementPickReceiptItemDto.java`
- `MaterialPurchaseSettlementInvoiceMatchReceiptItemDto.java`
- `SettlementReceiptGroupDto.java`

**Domain层**（12个文件）：
- `BulkMaterialCost.java`
- `InvoiceUsageDetailRepository.java`
- `MaterialInboundLedger.java`
- `MaterialInboundLedgerTransaction.java`
- `MaterialIntercompanyLedger.java`
- `MaterialPurchaseSettlement.java`
- `MaterialPurchaseSettlementFee.java`
- `MaterialPurchaseSettlementRepository.java`
- `StockTransaction.java`
- `MaterialPurchaseContractEntry.java`
- `MaterialShipment.java`
- `MaterialShipmentRepository.java`

### 3.4 前端文件重命名

| 序号 | 原文件路径 | 新文件路径 |
|------|-----------|-----------|
| 1 | `api/materialPurchaseReceiptApi.ts` | `api/materialReceiptApi.ts` |
| 2 | `service/MaterialPurchaseReceiptService.ts` | `service/MaterialReceiptService.ts` |
| 3 | `model/dto/MaterialPurchaseReceiptDto.ts` | `model/dto/MaterialReceiptDto.ts` |
| 4 | `model/dto/MaterialPurchaseReceiptItemDto.ts` | `model/dto/MaterialBatchDto.ts` |
| 5 | `model/dto/MaterialPurchaseReceiptVo.ts` | `model/dto/MaterialReceiptVo.ts` |
| 6 | `model/query/MaterialPurchaseReceiptQuery.ts` | `model/query/MaterialReceiptQuery.ts` |
| 7 | `model/enums/MaterialPurchaseReceiptStatus.ts` | `model/enums/MaterialReceiptStatus.ts` |
| 8 | `model/enums/MaterialPurchaseReceiptInvoiceStatus.ts` | `model/enums/InvoiceProgress.ts` |
| 9 | `view/manager/MaterialPurchaseReceiptMgr.vue` | `view/manager/MaterialReceiptMgr.vue` |
| 10 | `view/domain/material/MaterialPurchaseReceiptEdit.vue` | `view/domain/material/MaterialReceiptEdit.vue` |
| 11 | `view/domain/material/MaterialPurchaseReceiptItems.vue` | `view/domain/material/MaterialReceiptItems.vue` |
| 12 | `view/domain/material/MaterialPurchaseReceiptNotice.vue` | `view/domain/material/MaterialReceiptNotice.vue` |
| 13 | `view/domain/material/MaterialPurchaseReceiptAddDialog.vue` | `view/domain/material/MaterialReceiptAddDialog.vue` |
| 14 | `view/domain/material/MaterialPurchaseReceiptDeliveryDialog.vue` | `view/domain/material/MaterialReceiptDeliveryDialog.vue` |
| 15 | `view/support/select/MaterialPurchaseReceiptSelect.vue` | `view/support/select/MaterialReceiptSelect.vue` |
| 16 | `view/support/select/MaterialPurchaseReceiptSelectWindow.vue` | `view/support/select/MaterialReceiptSelectWindow.vue` |
| 17 | `view/support/link/MaterialPurchaseReceiptLink.vue` | `view/support/link/MaterialReceiptLink.vue` |
| 18 | `view/domain/settlement/MaterialPurchaseReceiptItemFeeEditor.vue` | `view/domain/settlement/MaterialBatchFeeEditor.vue` |

### 3.5 前端引用更新

**AppDescriptor.ts**：
- 更新导入语句
- 更新路由配置：`path: "/MaterialPurchaseReceiptMgr"` → `path: "/MaterialReceiptMgr"`

**SysDictionary.ts**：
- `MaterialPurchaseReceiptStatus` → `MaterialReceiptStatus`
- `MaterialPurchaseReceiptInvoiceStatus` → `InvoiceProgress`

**其他引用文件**（约20个文件）：
- `MaterialPurchaseSettlementReceipts.vue`
- `MaterialPurchaseSettlementReceiptItems.vue`
- `MaterialPurchaseSettlementFees.vue`
- `MaterialPurchaseInvoiceNotice.vue`
- `DeliveryRequestMaterials.vue`
- `ProductionMaterialRequestDetail.vue`
- `MaterialInboundLedgerDetail.vue`
- `MaterialInboundLedgerMgr.vue`
- `GarmentInvoiceCounterpartMgr.vue`
- `materialPurchaseSettlementApi.ts`
- `deliveryRequestApi.ts`
- `productionMaterialRequestApi.ts`
- `MaterialShipmentDto.ts`
- `MaterialPurchaseSettlementDto.ts`
- `MaterialPurchaseSettlementPickReceiptItemDto.ts`
- `MaterialPurchaseSettlementInvoiceMatchReceiptItemDto.ts`
- `BulkMaterialCostDto.ts`

### 3.6 数据库迁移

需要创建数据库迁移脚本：
```sql
-- 重命名表
ALTER TABLE material_purchase_receipt RENAME TO material_receipt;
ALTER TABLE material_purchase_receipt_item RENAME TO material_batch;

-- 重命名外键列
ALTER TABLE material_batch RENAME COLUMN receipt_id TO material_receipt_id;
```

---

## 四、执行步骤

### 步骤1：完成后端应用层文件重命名
1. 重命名Controller文件
2. 重命名Service文件
3. 重命名Converter文件
4. 重命名DTO/VO/Query文件
5. 重命名Action文件

### 步骤2：更新后端API路径
1. 更新Controller中的所有API路径

### 步骤3：更新后端所有引用
1. 更新所有import语句
2. 更新所有类名引用
3. 更新所有变量名引用

### 步骤4：完成前端文件重命名
1. 重命名API文件
2. 重命名Service文件
3. 重命名Model文件
4. 重命名Vue组件文件

### 步骤5：更新前端所有引用
1. 更新AppDescriptor.ts
2. 更新SysDictionary.ts
3. 更新所有import语句
4. 更新所有组件引用
5. 更新API路径引用

### 步骤6：验证
1. 运行后端测试：`./mvnw test`
2. 运行前端类型检查：`npm run typecheck`
3. 检查是否有遗漏的引用

### 步骤7：数据库迁移
1. 创建迁移脚本
2. 执行迁移

---

## 五、文件统计

| 类别 | 数量 |
|------|------|
| 后端需要重命名的文件 | 12个 |
| 后端需要修改引用的文件 | 约60个 |
| 前端需要重命名的文件 | 18个 |
| 前端需要修改引用的文件 | 约20个 |
| **总计** | **约110个文件** |

---

## 六、风险点

1. **数据库迁移**：需要确保生产环境数据安全迁移
2. **API兼容性**：前端API路径需要与后端同步更新
3. **缓存清理**：重命名后可能需要清理相关缓存
4. **测试覆盖**：确保所有相关测试用例都更新
