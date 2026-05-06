# 实体字段名和列名一致性修复 Spec

## Why

当前代码库中存在大量实体字段名和列名不一致的问题：
1. 字段名使用单单词（如 `order`、`schedule`），容易造成模糊和命名冲突
2. 字段名与类型名不一致（如 `PurchaseOrder contract` 而非 `PurchaseOrder purchaseOrder`）
3. 列名与字段名不匹配（如 `settlement_id` 对应 `PurchaseSettlement` 类型，应为 `purchase_settlement_id`）

这些问题导致代码可读性差、维护困难，容易引入 bug。

## What Changes

### 领域层（Domain）- 18个文件

#### PurchaseOrder contract 字段（9个文件）
- **BREAKING**: 字段名 `contract` / `order` → `purchaseOrder`
- **BREAKING**: 列名 `contract_id` / `order_id` → `purchase_order_id`

#### PurchaseOrderEntry contractEntry 字段（2个文件）
- **BREAKING**: 字段名 `contractEntry` / `orderEntry` → `purchaseOrderEntry`
- **BREAKING**: 列名 `contract_entry_id` / `order_entry_id` → `purchase_order_entry_id`

#### PurchaseSettlement settlement 列名（5个文件）
- **BREAKING**: 列名 `settlement_id` → `purchase_settlement_id`

#### ProductionSchedule schedule 字段（4个文件）
- **BREAKING**: 字段名 `schedule` → `productionSchedule`
- **BREAKING**: 列名 `schedule_id` → `production_schedule_id`

#### ProductionSettlement settlement 列名（1个文件）
- **BREAKING**: 列名 `settlement_id` → `production_settlement_id`

#### DeliveryBookingSettlement settlement 列名（2个文件）
- **BREAKING**: 列名 `settlement_id` → `delivery_booking_settlement_id`

### 应用层（Application）
- DTO/VO/Query/Command 字段名和 Schema 描述更新
- Converter 字段访问代码更新
- Service/Manager 字段访问代码更新

### 前端（UI）
- TypeScript DTO 字段名更新
- Vue 组件字段访问代码更新

### 数据库迁移
- 创建迁移脚本重命名所有外键列

## Impact

- Affected specs: 无
- Affected code:
  - 领域层：18个实体文件
  - 应用层：约 40-50 个文件（DTO/Converter/Service/Manager）
  - 前端：约 35-50 个文件（TypeScript/Vue）
  - 数据库：1个迁移脚本

## ADDED Requirements

### Requirement: 字段命名规范

系统 SHALL 遵循以下字段命名规范：
1. 字段名至少使用2个单词，避免模糊和命名冲突
2. 字段名与类型名保持一致（如 `PurchaseOrder purchaseOrder`）
3. 列名规范：`{字段名snake_case}_id`（如 `purchase_order_id`）

#### Scenario: 字段名与类型名一致
- **WHEN** 定义实体关联字段
- **THEN** 字段名应与类型名保持一致（首字母小写）

#### Scenario: 列名与字段名匹配
- **WHEN** 定义外键列名
- **THEN** 列名应为 `{字段名snake_case}_id`

## MODIFIED Requirements

### Requirement: PurchaseOrder 关联字段

所有关联到 PurchaseOrder 的实体字段 SHALL 使用以下命名：
- 字段名：`purchaseOrder`
- 列名：`purchase_order_id`

### Requirement: PurchaseOrderEntry 关联字段

所有关联到 PurchaseOrderEntry 的实体字段 SHALL 使用以下命名：
- 字段名：`purchaseOrderEntry`
- 列名：`purchase_order_entry_id`

### Requirement: PurchaseSettlement 关联字段

所有关联到 PurchaseSettlement 的实体字段 SHALL 使用以下列名：
- 列名：`purchase_settlement_id`

### Requirement: ProductionSchedule 关联字段

所有关联到 ProductionSchedule 的实体字段 SHALL 使用以下命名：
- 字段名：`productionSchedule`
- 列名：`production_schedule_id`

### Requirement: ProductionSettlement 关联字段

所有关联到 ProductionSettlement 的实体字段 SHALL 使用以下列名：
- 列名：`production_settlement_id`

### Requirement: DeliveryBookingSettlement 关联字段

所有关联到 DeliveryBookingSettlement 的实体字段 SHALL 使用以下列名：
- 列名：`delivery_booking_settlement_id`
