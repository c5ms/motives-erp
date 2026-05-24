# 删除 CustomsAcceptance（关务受理）Spec

## Why

出口单（ExportOrder）已具备完整的状态流转和报关信息，关务受理（CustomsAcceptance）作为中间层已不再必要，删除可简化业务流程。

## What Changes

- **BREAKING** 删除 CustomsAcceptance 实体及相关代码
- **BREAKING** 删除 ExportOrder/BulkShipment/MaterialExport 的 customsAcceptanceId 字段
- **BREAKING** 迁移财务逻辑（台账、利润账）到 ExportOrder
- 删除前端关务受理相关页面和组件

## Impact

### 影响范围统计

| 类别 | 文件数 | 风险等级 |
|------|--------|----------|
| 领域层实体 | 4 | 高 |
| 应用层服务 | 8 | 高 |
| 财务逻辑 | 3 | **极高** |
| 文档生成 | 4 | 高 |
| 前端页面 | 7 | 中 |
| 前端 API/DTO | 5 | 中 |
| **总计** | **41** | **极高** |

### 核心业务影响分析

#### 1. 财务逻辑（极高风险）

| 功能 | 当前位置 | 依赖 | 迁移方案 |
|------|----------|------|----------|
| 跨公司台账创建 | LedgerManager.createIntercompanyLedgerForCustomsAcceptance() | CustomsAcceptance | 迁移到 ExportOrderService.complete() |
| 利润账生成 | ProfitManager.generateProfitLedgers() | CustomsAcceptance | 迁移到 ExportOrderService.complete() |
| 成本台账出账 | LedgerManager.createLedgersForSettlement() | shipment.customsAcceptanceId | 改用 ExportOrder.status == COMPLETED |

#### 2. 文档生成（高风险）

| 功能 | 当前位置 | 迁移方案 |
|------|----------|----------|
| 发票/箱单/合同生成 | CustomsAcceptanceService.exportDocument() | 迁移到 ExportOrderService |
| 报关单生成 | CustomsAcceptanceService.generateDocuments() | 迁移到 ExportOrderService |
| Excel 模板填充 | CustomsAcceptanceExcelFiller | 重命名为 ExportOrderExcelFiller |

#### 3. 状态流转（中风险）

| 当前流程 | 新流程 |
|----------|--------|
| ExportOrder.submit() → CustomsAcceptance.addExportOrders() → CustomsAcceptance.submit() | ExportOrder.submit() → ExportOrder.complete() |

#### 4. 物料批次状态（中风险）

| 当前逻辑 | 新逻辑 |
|----------|--------|
| CustomsAcceptanceService.addExportOrders() 设置 MaterialBatch.exportProgress = ONGOING | ExportOrderService.complete() 设置 |
| CustomsAcceptanceService.submit() 设置 MaterialBatch.exportProgress = COMPLETED | ExportOrderService.complete() 设置 |

### 受影响的实体字段

| 实体 | 字段 | 处理方式 |
|------|------|----------|
| ExportOrder | customsAcceptanceId (@Deprecated) | 删除 |
| BulkShipment | customsAcceptanceId | 删除 |
| MaterialExport | customsAcceptanceId | 删除 |

## ADDED Requirements

### Requirement: ExportOrder 财务逻辑

系统 SHALL 在 ExportOrder 完成时触发财务逻辑：

#### Scenario: 出口单完成时创建台账
- **GIVEN** 出口单状态为 SUBMITTED
- **WHEN** 关务人员点击"完成报关"
- **THEN** 状态变更为 COMPLETED
- **AND** 创建跨公司台账（物料出口场景）
- **AND** 生成利润账

#### Scenario: 出口单撤销时删除台账
- **GIVEN** 出口单状态为 COMPLETED
- **WHEN** 用户撤销出口单
- **THEN** 删除关联的跨公司台账
- **AND** 删除关联的利润账

### Requirement: ExportOrder 文档生成

系统 SHALL 支持从出口单直接生成报关文档：

#### Scenario: 生成报关单据
- **GIVEN** 出口单状态为 COMPLETED
- **WHEN** 用户点击"生成报关单"
- **THEN** 生成发票、箱单、合同、报关单、申报要素

## REMOVED Requirements

### Requirement: CustomsAcceptance 实体

**Reason**: 出口单已具备完整功能，关务受理作为中间层不再必要
**Migration**: 
- 数据迁移：将 customs_acceptance 表数据归档
- 字段删除：删除 customs_acceptance_id 列

### Requirement: 关务受理前端页面

**Reason**: 功能已迁移到出口单
**Migration**: 删除以下页面
- CustomsAcceptanceMgr.vue
- CustomsAcceptanceEdit.vue
- CustomsAcceptanceRequests.vue
- CustomsAcceptanceShipments.vue
- CustomsAcceptanceDocuments.vue
- CustomsAcceptanceMaterialElements.vue

## 风险评估

### ⚠️ 极高风险

1. **财务数据一致性**：删除前必须确保所有历史关务受理的财务数据已正确迁移
2. **利润账关联**：利润账通过 customsAcceptanceId 关联，需迁移到 exportOrderId

### 建议的实施顺序

1. **第一阶段**：迁移财务逻辑到 ExportOrder（不删除 CustomsAcceptance）
2. **第二阶段**：迁移文档生成到 ExportOrder
3. **第三阶段**：验证新流程正确运行
4. **第四阶段**：删除 CustomsAcceptance 相关代码
5. **第五阶段**：数据库迁移

## 是否建议删除

### ❌ 暂不建议立即删除

**原因**：
1. 财务逻辑高度耦合，迁移风险极大
2. 需要先完成 ExportOrder 的财务逻辑迁移
3. 需要验证新流程的业务正确性

### ✅ 建议的替代方案

**方案：保留 CustomsAcceptance，但简化流程**

1. 保留实体，但标记为 `@Deprecated`
2. 新业务直接使用 ExportOrder
3. 历史数据保持不变
4. 逐步迁移财务逻辑

这样可以：
- 避免大规模代码变更风险
- 保持历史数据完整性
- 渐进式迁移，降低风险
