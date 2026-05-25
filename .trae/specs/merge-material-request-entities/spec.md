# 合并物料需求实体 Spec

## Why

大货订单与排产计划已改为一对一关系，采购需求（MaterialRequest）和生产需求（ProductionMaterialRequest）可以合并为一个实体，简化数据模型和查询逻辑。

## What Changes

- 合并 MaterialRequest 和 ProductionMaterialRequest 为一个实体
- **BREAKING** 删除 ProductionMaterialRequest 实体及相关代码
- **BREAKING** 删除 ProductionMaterialRequestItem 实体及相关代码
- MaterialRequest 新增生产维度字段
- 数据迁移：将 ProductionMaterialRequest 数据合并到 MaterialRequest

## Impact

- Affected specs: 物料需求计算、采购收料、生产发料、核料
- Affected code: 
  - MaterialRequest, MaterialRequestItem
  - ProductionMaterialRequest, ProductionMaterialRequestItem（删除）
  - MaterialCalculator（计算逻辑调整）
  - MaterialReceiptService（收料逻辑调整）
  - ProductionManager（发料逻辑调整）
  - 前端相关页面

## ADDED Requirements

### Requirement: MaterialRequest 支持生产维度

MaterialRequest 实体 SHALL 同时支持采购维度和生产维度的数据。

#### Scenario: BOM 生效时创建物料需求

- **WHEN** BOM 生效
- **THEN** 创建 MaterialRequest，计算采购需求量（demandQty = 订单数量 × 采购单耗）
- **AND** 生产需求字段（productionDemandQty, productionSchedule）为空

#### Scenario: 排产确认时更新物料需求

- **WHEN** 排产确认
- **THEN** 更新 MaterialRequest，设置 productionSchedule 关联
- **AND** 计算生产需求量（productionDemandQty = 排产数量 × 生产单耗）
- **AND** 计算采购分发需求（purchaseDemandQty = 排产数量 × 采购单耗）

### Requirement: MaterialRequestItem 支持生产维度

MaterialRequestItem 实体 SHALL 同时支持采购维度和生产维度的数据。

#### Scenario: 物料需求明细包含生产字段

- **WHEN** 查询物料需求明细
- **THEN** 返回采购需求量（demandQty）和生产需求量（productionDemandQty）

## MODIFIED Requirements

### Requirement: 采购收料关联物料需求

采购收料时 SHALL 通过 BulkOrder 直接关联 MaterialRequest。

#### Scenario: 获取可用物料需求

- **WHEN** 采购收料选择物料需求
- **THEN** 通过 bulkOrder 直接查询 MaterialRequest
- **AND** 不再需要通过 bulkMaterial + bulkOrder 间接查询

### Requirement: 生产发料查询物料需求

生产发料时 SHALL 查询有关联排产的 MaterialRequest。

#### Scenario: 查询待发料物料

- **WHEN** 查询待发料物料
- **THEN** 查询 productionSchedule 不为空的 MaterialRequest

## REMOVED Requirements

### Requirement: ProductionMaterialRequest 实体

**Reason**: 与 MaterialRequest 合并，一对一关系下不再需要单独实体

**Migration**: 
1. 将 ProductionMaterialRequest 数据迁移到 MaterialRequest
2. 更新所有引用 ProductionMaterialRequest 的代码
3. 删除 ProductionMaterialRequest 相关表和代码

### Requirement: ProductionMaterialRequestItem 实体

**Reason**: 与 MaterialRequestItem 合并

**Migration**: 
1. 将 ProductionMaterialRequestItem 数据迁移到 MaterialRequestItem
2. 更新所有引用代码
3. 删除相关表和代码
