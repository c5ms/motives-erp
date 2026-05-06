# 第一轮：Settlement 字段规范化

## Why

解决 `settlement` 字段命名歧义问题。当同时存在 `PurchaseSettlement` 和 `ProductionSettlement` 时，`settlement` 字段名有歧义，容易导致类型混淆和代码可读性问题。

## What Changes

### 实体字段修改（6 个）

- BulkMaterialCost.settlement → purchaseSettlement
- MaterialBatch.settlement → purchaseSettlement
- MaterialInboundLedger.settlement → purchaseSettlement
- MaterialReceipt.settlement → purchaseSettlement
- PurchaseSettlementFee.settlement → purchaseSettlement
- ProductionSettlementFee.settlement → productionSettlement

### 数据库列名修改

- **BREAKING**: 6 个表的外键列名需要修改

### DTO 字段修改

- 6 个 DTO 类的字段名需要同步修改

### Converter 修改

- 6 个 Converter 类的字段映射需要更新

### Service/Manager 修改

- 所有使用 `.getSettlement()` 和 `.setSettlement()` 的地方需要更新

### 前端修改

- 6 个 TypeScript 类型定义需要更新
- 所有 Vue 组件中使用 `settlement` 字段的地方需要更新

## Impact

- Affected specs: 无
- Affected code:
  - 后端：78 个文件
  - 前端：53 个文件
  - 数据库：6 个表

## ADDED Requirements

### Requirement: Settlement 字段命名规范化

系统应使用明确的字段名来引用 Settlement 实体，避免歧义。

#### Scenario: PurchaseSettlement 字段

- **WHEN** 实体引用 PurchaseSettlement 类型
- **THEN** 字段名应为 `purchaseSettlement`
- **AND** 数据库列名应为 `purchase_settlement_id`

#### Scenario: ProductionSettlement 字段

- **WHEN** 实体引用 ProductionSettlement 类型
- **THEN** 字段名应为 `productionSettlement`
- **AND** 数据库列名应为 `production_settlement_id`

## MODIFIED Requirements

### Requirement: 数据库外键列命名

数据库外键列名应与实体字段名保持一致。

#### Scenario: 外键列名格式

- **WHEN** 实体字段名为 `purchaseSettlement`
- **THEN** 数据库列名应为 `purchase_settlement_id`

## REMOVED Requirements

无
