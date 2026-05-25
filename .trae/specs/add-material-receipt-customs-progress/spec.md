# MaterialReceipt 新增报关进度属性 Spec

## Why

MaterialReceipt 已有 shipmentProgress（出运进度）属性用于前端展示收料单的出运状态。但缺少报关进度跟踪属性
导致前端无法直接展示收料单整体的报关状态
需要支持"只报关没有物流"的场景

## What Changes

- MaterialReceipt 实体新增 customsProgress 属性（CustomsProgress 枚举）
- MaterialReceiptDto 新增 customsProgress 字段
- MaterialReceiptConverter 新增 customsProgress 映射
- 数据库新增 material_receipt.customs_progress 列
- Flyway 迁移脚本处理历史数据
- 前端 MaterialReceiptDto.ts 新增 customsProgress 字段
- 前端 MaterialReceiptEdit.vue 显示报关状态

- 前端 MaterialReceiptMgr.vue 显示报关状态列

## Impact

- Affected specs: 无
- Affected code:
  - `MaterialReceipt.java` - 新增属性
  - `MaterialReceiptDto.java` - 新增字段
  - `MaterialReceiptConverter.java` - 新增映射
  - `MaterialReceiptDto.ts` - 新增字段
  - `MaterialReceiptEdit.vue` - 显示报关状态
  - `MaterialReceiptMgr.vue` - 显示报关状态列
  - Flyway 迁移脚本

## ADDED Requirements

### Requirement: MaterialReceipt 报关进度属性

MaterialReceipt 实体 SHALL 提供 customsProgress 属性
用于跟踪收料单整体的报关进度

#### Scenario: 新建收料单默认值
- **WHEN** 创建新的 MaterialReceipt
- **THEN** customsProgress 默认值为 NA（不涉及报关）

#### Scenario: 收料单批次加入报关受理
- **WHEN** MaterialReceipt 的批次关联的 MaterialShipment 所在的 DeliveryRequest 被添加到报关受理
- **THEN** MaterialReceipt.customsProgress 设置为 ONGOING

#### Scenario: 收料单批次移出报关受理
- **WHEN** MaterialReceipt 的批次关联的 MaterialShipment 所在的 DeliveryRequest 从报关受理移除
- **THEN** MaterialReceipt.customsProgress 回退为 PENDING

#### Scenario: 报关受理提交
- **WHEN** 报关受理提交生效
- **THEN** MaterialReceipt.customsProgress 设置为 COMPLETED

#### Scenario: 报关受理撤销
- **WHEN** 报关受理撤销
- **THEN** MaterialReceipt.customsProgress 回退为 ONGOING

### Requirement: 报关进度同步机制
系统 SHALL 在 DeliveryRequest.customsProgress 变更时同步更新关联的 MaterialReceipt.customsProgress

#### Scenario: 同步时机
- **WHEN** DeliveryRequest.assignToCustomsDeclaration() 被调用
- **THEN** 所有关联的 MaterialReceipt.customsProgress 设置为 ONGOING

#### Scenario: 移除同步
- **WHEN** DeliveryRequest.unassignCustomsDeclaration() 被调用
- **THEN** 所有关联的 MaterialReceipt.customsProgress 设置为 PENDING

#### Scenario: 完成同步
- **WHEN** DeliveryRequest.completeCustoms() 被调用
- **THEN** 所有关联的 MaterialReceipt.customsProgress 设置为 COMPLETED

#### Scenario: 撤销完成同步
- **WHEN** DeliveryRequest.uncompleteCustoms() 被调用
- **THEN** 所有关联的 MaterialReceipt.customsProgress 设置为 ONGOING

### Requirement: 历史数据迁移
系统 SHALL 通过 Flyway 迁移脚本正确设置现有数据的 customsProgress 初始值

#### Scenario: 已关联报关受理的数据
- **WHEN** MaterialReceipt 的批次关联了 DeliveryRequest 且 DeliveryRequest.customsDeclarationId 不为空
- **THEN** customsProgress 设置为对应的 DeliveryRequest.customsProgress 值

#### Scenario: 未关联报关受理的数据
- **WHEN** MaterialReceipt 的批次未关联 DeliveryRequest 或 DeliveryRequest.customsDeclarationId 为空
- **THEN** customsProgress 设置为 NA