# MaterialBatch 新增报关进度属性 Spec

## Why

当前业务模型中，MaterialBatch 已有 shipmentProgress（出运进度）属性用于前端展示批次的出运状态。但随着业务模型优化，需要支持"只报关没有物流"的场景，MaterialBatch 缺少报关进度跟踪属性，导致前端无法直接展示批次的报关状态。

## What Changes

- MaterialBatch 实体新增 customsProgress 属性（CustomsProgress 枚举）
- MaterialBatchDto 新增 customsProgress 字段
- MaterialBatchConverter 新增 customsProgress 映射
- CustomsDeclarationService 在推进 DeliveryRequest.customsProgress 时同步更新 MaterialBatch.customsProgress
- 数据库新增 material_batch.customs_progress 列
- Flyway 迁移脚本处理历史数据

## Impact

- Affected specs: 无
- Affected code:
  - `MaterialBatch.java` - 新增属性
  - `MaterialBatchDto.java` - 新增字段
  - `MaterialBatchConverter.java` - 新增映射
  - `CustomsDeclarationService.java` - 同步逻辑
  - `DeliveryRequestService.java` - 移除物料出运时回退报关进度
  - Flyway 迁移脚本

## ADDED Requirements

### Requirement: MaterialBatch 报关进度属性

MaterialBatch 实体 SHALL 提供 customsProgress 属性，用于跟踪批次的报关进度。

#### Scenario: 新建批次默认值
- **WHEN** 创建新的 MaterialBatch
- **THEN** customsProgress 默认值为 NA（不涉及报关）

#### Scenario: 批次加入报关受理
- **WHEN** MaterialBatch 关联的 MaterialShipment 所在的 DeliveryRequest 被添加到报关受理
- **THEN** MaterialBatch.customsProgress 设置为 ONGOING

#### Scenario: 批次移出报关受理
- **WHEN** MaterialBatch 关联的 MaterialShipment 所在的 DeliveryRequest 从报关受理移除
- **THEN** MaterialBatch.customsProgress 回退为 PENDING

#### Scenario: 报关受理提交
- **WHEN** 报关受理提交生效
- **THEN** MaterialBatch.customsProgress 设置为 COMPLETED

#### Scenario: 报关受理撤销
- **WHEN** 报关受理撤销
- **THEN** MaterialBatch.customsProgress 回退为 ONGOING

### Requirement: 报关进度同步机制

系统 SHALL 在 DeliveryRequest.customsProgress 变更时同步更新关联的 MaterialBatch.customsProgress。

#### Scenario: 同步时机
- **WHEN** DeliveryRequest.assignToCustomsDeclaration() 被调用
- **THEN** 所有关联的 MaterialBatch.customsProgress 设置为 ONGOING

#### Scenario: 移除同步
- **WHEN** DeliveryRequest.unassignCustomsDeclaration() 被调用
- **THEN** 所有关联的 MaterialBatch.customsProgress 设置为 PENDING

#### Scenario: 完成同步
- **WHEN** DeliveryRequest.completeCustoms() 被调用
- **THEN** 所有关联的 MaterialBatch.customsProgress 设置为 COMPLETED

#### Scenario: 撤销完成同步
- **WHEN** DeliveryRequest.uncompleteCustoms() 被调用
- **THEN** 所有关联的 MaterialBatch.customsProgress 设置为 ONGOING

### Requirement: 历史数据迁移

系统 SHALL 通过 Flyway 迁移脚本正确设置现有数据的 customsProgress 初始值。

#### Scenario: 已关联报关受理的数据
- **WHEN** MaterialBatch 的 MaterialShipment 关联了 DeliveryRequest 且 DeliveryRequest.customsDeclarationId 不为空
- **THEN** customsProgress 设置为对应的 DeliveryRequest.customsProgress 值

#### Scenario: 未关联报关受理的数据
- **WHEN** MaterialBatch 的 MaterialShipment 未关联 DeliveryRequest 或 DeliveryRequest.customsDeclarationId 为空
- **THEN** customsProgress 设置为 NA
