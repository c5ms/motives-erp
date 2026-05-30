# MaterialExport → MaterialShipment 重构计划

## 一、重命名映射表

| 原名称 | 新名称 | 类型 | 影响范围 |
|--------|--------|------|----------|
| MaterialExport | MaterialShipment | 领域实体 | 后端领域层 |
| MaterialExportRepository | MaterialShipmentRepository | Repository | 后端领域层 |
| MaterialExportConverter | MaterialShipmentConverter | Converter | 后端应用层 |
| MaterialExportDto | MaterialShipmentDto | DTO | 后端应用层 + 前端 |
| MaterialExportAgg | MaterialShipmentAgg | 聚合类 | 后端应用层 |
| UpdateMaterialExportCommand | UpdateMaterialShipmentCommand | Command | 后端应用层 |
| materialExport | materialShipment | 变量名 | 全链路 |
| material_export | material_shipment | 表名/列名 | 数据库 |

## 二、文件操作清单

### 后端文件 - 需要重命名

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | `domain/shipment/exp/MaterialExport.java` → `MaterialShipment.java` | 领域实体 |
| 重命名 | `domain/shipment/exp/MaterialExportRepository.java` → `MaterialShipmentRepository.java` | Repository |
| 重命名 | `application/converter/MaterialExportConverter.java` → `MaterialShipmentConverter.java` | Converter |
| 重命名 | `application/model/dto/MaterialExportDto.java` → `MaterialShipmentDto.java` | DTO |
| 重命名 | `application/model/command/UpdateMaterialExportCommand.java` → `UpdateMaterialShipmentCommand.java` | Command |
| 重命名 | `application/service/support/MaterialExportAgg.java` → `MaterialShipmentAgg.java` | 聚合类 |

### 后端引用修改 - 43个文件

| 文件路径 | 引用类型 |
|----------|----------|
| `application/service/ShipmentOrderService.java` | import, 类型引用 |
| `application/service/MaterialReceiptService.java` | import, 类型引用 |
| `application/service/ExportOrderService.java` | import, 类型引用 |
| `application/service/BulkCostService.java` | import, 类型引用 |
| `application/service/PurchaseOrderService.java` | import, 类型引用 |
| `application/service/support/ShipmentFeeAllocator.java` | import, 类型引用 |
| `application/manager/ProfitManager.java` | import, 类型引用 |
| `application/manager/LedgerManager.java` | import, 类型引用 |
| `application/manager/PriceCalculator.java` | import, 类型引用 |
| `application/manager/CustomsManager.java` | import, 类型引用 |
| `application/converter/BulkCostConverter.java` | import, 类型引用 |
| `application/converter/BulkMaterialCostFreightConverter.java` | import, 类型引用 |
| `application/converter/LogisticsFeeAllocationConverter.java` | import, 类型引用 |
| `application/controller/ExportOrderController.java` | import, 类型引用 |
| `domain/shipment/exp/ExportOrder.java` | 关联实体 |
| `domain/shipment/exp/BulkShipment.java` | 关联实体 |
| `domain/shipment/logistics/ShipmentFeeAllocation.java` | 外键引用 |
| `domain/shipment/logistics/ShipmentFeeAllocationRepository.java` | 方法签名 |
| `domain/material/receive/MaterialBatch.java` | 关联实体 |
| `domain/bulk/cost/BulkFreightCost.java` | 外键引用 |
| `domain/bulk/cost/BulkCost.java` | 外键引用 |
| `domain/financial/profit/ShipmentProfitLedger.java` | 外键引用 |
| `domain/financial/profit/ShipmentProfitLedgerRepository.java` | 方法签名 |
| `domain/financial/material/MaterialInboundLedger.java` | 外键引用 |
| `domain/financial/material/MaterialIntercompanyLedger.java` | 外键引用 |
| `domain/financial/material/MaterialIntercompanyLedgerRepository.java` | 方法签名 |
| `domain/financial/material/MaterialIntercompanyLedgerTransactionRepository.java` | 方法签名 |

### 前端文件 - 需要重命名

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | `model/dto/MaterialExportDto.ts` → `MaterialShipmentDto.ts` | DTO 接口 |

### 前端引用修改

| 文件路径 | 引用类型 |
|----------|----------|
| `api/exportOrderApi.ts` | import, 类型引用 |
| `api/logisticsAcceptanceApi.ts` | import, 类型引用 |
| `model/command/UpdateCustomsInfoCommand.ts` | import, 类型引用 |
| `model/dto/BulkShipmentDto.ts` | 类型引用 |
| `view/domain/delivery/ExportOrderMaterials.vue` | import, 类型引用 |
| `view/domain/delivery/LogisticsAcceptanceShipments.vue` | import, 类型引用 |
| `view/domain/delivery/LogisticsAcceptanceEdit.vue` | import, 类型引用 |
| `view/manager/LogisticsAcceptanceMgr.vue` | import, 类型引用 |

## 三、字段映射表

| 原字段 | 新字段 | 类型 | 出现位置 |
|--------|--------|------|----------|
| materialExportId | materialShipmentId | 外键 | Props/Params/API |
| MaterialExportDto | MaterialShipmentDto | 类型 | 全链路 |
| materialExports | materialShipments | 变量 | Vue 组件 |
| materialExport | materialShipment | 变量 | Vue 组件/API |

## 四、数据库变更

| 原表名/列名 | 新表名/列名 | SQL |
|-------------|-------------|-----|
| material_export | material_shipment | `ALTER TABLE material_export RENAME TO material_shipment;` |
| material_export_id | material_shipment_id | `ALTER TABLE xxx CHANGE material_export_id material_shipment_id BIGINT;` |

## 五、执行步骤

### 阶段一：后端重构

1. 重命名实体文件和类名
2. 重命名 Repository 文件和接口名
3. 重命名 Converter 文件和类名
4. 重命名 DTO 文件和类名
5. 重命名 Command 文件和类名
6. 重命名 Agg 文件和类名
7. 全局替换引用
8. 编译验证

### 阶段二：前端重构

1. 重命名 DTO 文件
2. 更新所有 import 语句
3. 更新类型引用
4. 更新变量名
5. 类型检查验证

### 阶段三：验证

1. 后端编译通过
2. 后端测试通过
3. 前端类型检查通过

## 六、验证清单

- [ ] 后端编译通过
- [ ] 后端测试通过
- [ ] 前端类型检查通过
- [ ] 页面功能正常
