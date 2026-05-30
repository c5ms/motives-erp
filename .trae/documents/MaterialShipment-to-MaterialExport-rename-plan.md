# MaterialShipment → MaterialExport 重构计划

## 一、重命名映射表

| 原名称 | 新名称 | 类型 | 影响范围 |
|--------|--------|------|----------|
| MaterialShipment | MaterialExport | 领域实体 | 后端领域层 |
| MaterialShipmentRepository | MaterialExportRepository | Repository | 后端领域层 |
| MaterialShipmentConverter | MaterialExportConverter | Converter | 后端应用层 |
| MaterialShipmentDto | MaterialExportDto | DTO | 后端应用层 + 前端 |
| materialShipment | materialExport | 变量名 | 全链路 |
| material_shipment | material_export | 表名/列名 | 数据库 |

## 二、文件操作清单

### 后端文件（用户执行）

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | `domain/shipment/exp/MaterialShipment.java` → `MaterialExport.java` | 领域实体 |
| 重命名 | `domain/shipment/exp/MaterialShipmentRepository.java` → `MaterialExportRepository.java` | Repository |
| 重命名 | `application/converter/MaterialShipmentConverter.java` → `MaterialExportConverter.java` | Converter |
| 重命名 | `application/model/dto/MaterialShipmentDto.java` → `MaterialExportDto.java` | DTO |

### 后端引用修改（用户执行）

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 修改 | `application/service/CustomsAcceptanceService.java` | 引用 MaterialShipment |
| 修改 | `application/service/ShipmentOrderService.java` | 引用 MaterialShipment |
| 修改 | `application/service/support/MaterialExportAgg.java` | 引用 MaterialShipment |
| 修改 | `application/service/PurchaseOrderService.java` | 引用 MaterialShipment |
| 修改 | `application/service/LogisticsAcceptanceService.java` | 引用 MaterialShipment |
| 修改 | `application/manager/PriceCalculator.java` | 引用 MaterialShipment |
| 修改 | `application/manager/ProfitManager.java` | 引用 MaterialShipment |
| 修改 | `application/manager/LedgerManager.java` | 引用 MaterialShipment |
| 修改 | `application/service/BulkCostService.java` | 引用 MaterialShipment |
| 修改 | `application/converter/BulkCostConverter.java` | 引用 MaterialShipment |
| 修改 | `application/converter/BulkMaterialCostFreightConverter.java` | 引用 MaterialShipment |
| 修改 | `application/converter/LogisticsFeeAllocationConverter.java` | 引用 MaterialShipment |
| 修改 | `application/converter/LogisticsAcceptanceConverter.java` | 引用 MaterialShipment |
| 修改 | `application/service/support/LogisticsFeeAllocator.java` | 引用 MaterialShipment |
| 修改 | `application/service/support/CustomsAcceptanceExportAggregator.java` | 引用 MaterialShipment |
| 修改 | `application/service/support/CustomsAcceptanceDocumentBuilder.java` | 引用 MaterialShipment |
| 修改 | `application/service/MaterialReceiptService.java` | 引用 MaterialShipment |
| 修改 | `application/service/ExportOrderService.java` | 引用 MaterialShipment |
| 修改 | `application/controller/LogisticsAcceptanceController.java` | 引用 MaterialShipment |
| 修改 | `application/controller/ExportOrderController.java` | 引用 MaterialShipment |
| 修改 | `application/controller/CustomsAcceptanceController.java` | 引用 MaterialShipment |
| 修改 | `application/model/command/UpdateCustomsInfoCommand.java` | 引用 MaterialShipment |
| 修改 | `domain/shipment/exp/ExportOrder.java` | 引用 MaterialShipment |
| 修改 | `domain/bulk/cost/BulkFreightCost.java` | 引用 MaterialShipment |
| 修改 | `domain/material/receive/MaterialBatch.java` | 引用 MaterialShipment |
| 修改 | `domain/shipment/logistics/LogisticsFeeAllocation.java` | 引用 MaterialShipment |
| 修改 | `domain/shipment/logistics/LogisticsFeeAllocationRepository.java` | 引用 MaterialShipment |
| 修改 | `domain/financial/profit/ShipmentProfitLedger.java` | 引用 MaterialShipment |
| 修改 | `domain/financial/profit/ShipmentProfitLedgerRepository.java` | 引用 MaterialShipment |
| 修改 | `domain/financial/material/MaterialInboundLedger.java` | 引用 MaterialShipment |
| 修改 | `domain/financial/material/MaterialIntercompanyLedger.java` | 引用 MaterialShipment |
| 修改 | `domain/financial/material/MaterialIntercompanyLedgerRepository.java` | 引用 MaterialShipment |
| 修改 | `domain/financial/material/MaterialIntercompanyLedgerTransactionRepository.java` | 引用 MaterialShipment |

### 前端文件（AI执行）

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | `model/dto/MaterialShipmentDto.ts` → `MaterialExportDto.ts` | DTO 接口 |

### 前端引用修改（AI执行）

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 修改 | `api/exportOrderApi.ts` | 引用 MaterialShipmentDto |
| 修改 | `api/customsAcceptanceApi.ts` | 引用 MaterialShipmentDto |
| 修改 | `api/logisticsAcceptanceApi.ts` | 引用 MaterialShipmentDto |
| 修改 | `model/command/UpdateCustomsInfoCommand.ts` | 引用 MaterialShipmentDto |
| 修改 | `model/dto/BulkMaterialCostFreightDto.ts` | 引用 materialShipmentId |
| 修改 | `model/dto/MaterialIntercompanyLedgerTransactionDto.ts` | 引用 materialShipmentId |
| 修改 | `model/dto/LogisticsFeeAllocationDto.ts` | 引用 materialShipmentId |
| 修改 | `view/domain/customs/CustomsAcceptanceShipments.vue` | 引用 materialShipments |
| 修改 | `view/domain/delivery/ExportOrderMaterials.vue` | 引用 MaterialShipmentDto |
| 修改 | `view/domain/delivery/LogisticsAcceptanceShipments.vue` | 引用 materialShipments |

## 三、字段映射表（关键）

| 原字段 | 新字段 | 类型 | 出现位置 |
|--------|--------|------|----------|
| materialShipmentId | materialExportId | 外键 | Props/Params/API |
| MaterialShipmentDto | MaterialExportDto | 类型 | 全链路 |
| materialShipments | materialExports | 变量 | Vue 组件 |
| materialShipment | materialExport | 变量 | Vue 组件/API |

## 四、API 路径变更

| 原 API 参数 | 新 API 参数 | 说明 |
|-------------|-------------|------|
| `materialShipmentId` | `materialExportId` | API 参数名 |
| `listMaterialShipments` | `listMaterialExports` | API 方法名 |
| `removeMaterial?materialShipmentId=` | `removeMaterial?materialExportId=` | API URL |
| `markMaterialShipmentStocked` | `markMaterialExportStocked` | API 方法名 |
| `listMaterialShipmentFeeAllocations` | `listMaterialExportFeeAllocations` | API 方法名 |

## 五、数据库变更

| 原表名/列名 | 新表名/列名 | SQL |
|-------------|-------------|-----|
| material_shipment | material_export | `ALTER TABLE material_shipment RENAME TO material_export;` |
| material_shipment_id | material_export_id | `ALTER TABLE xxx CHANGE material_shipment_id material_export_id BIGINT;` |

## 六、执行步骤

### 阶段三：后端重构（用户执行）

1. **重命名实体文件**
   - `MaterialShipment.java` → `MaterialExport.java`
   - 修改类名、构造函数、`@Entity` 名称

2. **重命名 Repository**
   - `MaterialShipmentRepository.java` → `MaterialExportRepository.java`
   - 修改接口名、方法名

3. **重命名 Converter**
   - `MaterialShipmentConverter.java` → `MaterialExportConverter.java`
   - 修改类名、方法签名

4. **重命名 DTO**
   - `MaterialShipmentDto.java` → `MaterialExportDto.java`
   - 修改类名

5. **全局替换引用**
   - 全局搜索 `MaterialShipment` 替换为 `MaterialExport`
   - 全局搜索 `materialShipment` 替换为 `materialExport`

6. **编译验证**
   - `./mvnw compile`

### 阶段四：前端重构（AI执行）

1. **重命名 DTO 文件**
   - `MaterialShipmentDto.ts` → `MaterialExportDto.ts`

2. **修改引用文件**
   - 更新所有 import 语句
   - 更新类型引用
   - 更新变量名

3. **类型检查**
   - `npm run typecheck`

### 阶段五：验证

1. 后端编译通过
2. 前端类型检查通过
3. 启动应用验证功能

### 阶段六：数据库迁移

1. 创建迁移脚本
2. 执行迁移

## 七、验证清单

- [ ] 后端编译通过
- [ ] 后端测试通过
- [ ] 前端类型检查通过
- [ ] 页面功能正常
- [ ] 数据库迁移成功

---

## 执行分工

| 阶段 | 执行者 | 状态 |
|------|--------|------|
| 阶段三：后端重构 | 用户 | 待执行 |
| 阶段四：前端重构 | AI | 待执行 |
| 阶段五：验证 | 协作 | 待执行 |
| 阶段六：数据库迁移 | AI | 待执行 |
