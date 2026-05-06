# 第二轮：Contract 和 ShipmentCost 字段规范化

## Why

解决 `contract` 和 `shipmentCost` 字段命名不一致问题。当实体引用 `ProductionContract` 类型时，字段名应为 `productionContract` 而非 `contract`；当实体引用 `BulkShipmentCost` 类型时，字段名应为 `bulkShipmentCost` 而非 `shipmentCost`。

## What Changes

### 实体字段修改（5 个）

- ProductionSchedule.contract → productionContract
- ProductionSettlement.contract → productionContract
- BulkShipment.shipmentCost → bulkShipmentCost
- BulkMaterialCost.shipmentCost → bulkShipmentCost
- BulkShipmentCostDetail.shipmentCost → bulkShipmentCost

### 数据库列名修改

- **BREAKING**: 5 个表的外键列名需要修改

### DTO 字段修改

- 相关 DTO 类的字段名需要同步修改

### Converter 修改

- 相关 Converter 类的字段映射需要更新

### Service/Manager 修改

- 所有使用 `.getContract()` 和 `.setContract()` 的地方需要更新
- 所有使用 `.getShipmentCost()` 和 `.setShipmentCost()` 的地方需要更新

### 前端修改

- 相关 TypeScript 类型定义需要更新
- 所有 Vue 组件中使用 `contract` 和 `shipmentCost` 字段的地方需要更新

## Impact

- Affected specs: 无
- Affected code:
  - 后端：约 50 个文件
  - 前端：约 30 个文件
  - 数据库：5 个表

## ADDED Requirements

### Requirement: ProductionContract 字段命名规范化

系统应使用明确的字段名来引用 ProductionContract 实体，避免歧义。

#### Scenario: ProductionContract 字段

- **WHEN** 实体引用 ProductionContract 类型
- **THEN** 字段名应为 `productionContract`
- **AND** 数据库列名应为 `production_contract_id`

### Requirement: BulkShipmentCost 字段命名规范化

系统应使用明确的字段名来引用 BulkShipmentCost 实体，避免歧义。

#### Scenario: BulkShipmentCost 字段

- **WHEN** 实体引用 BulkShipmentCost 类型
- **THEN** 字段名应为 `bulkShipmentCost`
- **AND** 数据库列名应为 `bulk_shipment_cost_id`

## MODIFIED Requirements

### Requirement: 数据库外键列命名

数据库外键列名应与实体字段名保持一致。

#### Scenario: 外键列名格式

- **WHEN** 实体字段名为 `productionContract`
- **THEN** 数据库列名应为 `production_contract_id`

## REMOVED Requirements

无
