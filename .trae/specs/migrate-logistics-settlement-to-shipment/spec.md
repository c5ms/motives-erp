# 迁移 LogisticsSettlement 到 Shipment 包 Spec

## Why
`com.motiveschina.erp.domain.shipment.logistics` 包已废弃，`LogisticsAcceptance` 和 `LogisticsFee` 被 `ShipmentOrder` 和 `ShipmentFee` 替代。但 `LogisticsSettlement`（财务结算）仍依赖 logistics 包，导致无法删除废弃代码。

**业务决策**：结算粒度从"一批货物"改为"一票货物"，即 LogisticsSettlement 关联单个 ShipmentOrder。

## What Changes
- **LogisticsSettlement**: 将 `logisticsAcceptance` 字段改为 `shipmentOrder`（一对一关联）
- **LogisticsSettlementFee**: 将 `logisticsFee` 字段改为 `shipmentFee`（一对一关联）
- **ShipmentFee**: 添加 `settlement` 和 `isSettled` 字段
- **数据库迁移**: 修改列名 `logistics_acceptance_id` → `shipment_order_id`, `logistics_fee_id` → `shipment_fee_id`
- **应用层**: 所有引用 logistics 包的代码改为 shipment 包
- **删除**: 删除 `com.motiveschina.erp.domain.shipment.logistics` 包

## Impact
- Affected specs: 无
- Affected code:
  - `domain.financial.settlement.LogisticsSettlement`
  - `domain.financial.settlement.LogisticsSettlementFee`
  - `domain.shipment.shipment.ShipmentFee`
  - 所有引用 `LogisticsAcceptance`/`LogisticsFee` 的 Service/Converter/Manager

## ADDED Requirements

### Requirement: ShipmentFee 支持结算状态
ShipmentFee SHALL 支持结算状态跟踪：
- 添加 `isSettled` 字段（Boolean，默认 false）
- 添加 `settlement` 字段（关联 LogisticsSettlement）

#### Scenario: 费用被结算
- **WHEN** 费用被添加到结算单并提交
- **THEN** `isSettled` = true，`settlement` 关联结算单

#### Scenario: 结算单被撤销
- **WHEN** 结算单被撤销
- **THEN** `isSettled` = false，`settlement` 解除关联

### Requirement: LogisticsSettlement 关联 ShipmentOrder
LogisticsSettlement SHALL 关联 ShipmentOrder（一票货物）：
- 字段名从 `logisticsAcceptance` 改为 `shipmentOrder`
- 数据库列名从 `logistics_acceptance_id` 改为 `shipment_order_id`
- `create()` 方法参数从 `LogisticsAcceptance` 改为 `ShipmentOrder`

#### Scenario: 创建结算单
- **WHEN** 用户为出货单创建结算单
- **THEN** 结算单关联该 ShipmentOrder

### Requirement: LogisticsSettlementFee 关联 ShipmentFee
LogisticsSettlementFee SHALL 关联 ShipmentFee：
- 字段名从 `logisticsFee` 改为 `shipmentFee`
- 数据库列名从 `logistics_fee_id` 改为 `shipment_fee_id`
- `from()` 方法参数从 `LogisticsFee` 改为 `ShipmentFee`

#### Scenario: 添加费用到结算单
- **WHEN** 用户添加 ShipmentFee 到结算单
- **THEN** 创建 LogisticsSettlementFee 关联该 ShipmentFee

### Requirement: 结算粒度变更
结算单结算粒度从"一批货物"变为"一票货物"：
- 一个 ShipmentOrder 可以有多个结算单（不同货代、不同费用类型）
- 一个结算单只结算一个 ShipmentOrder 的费用

## MODIFIED Requirements

### Requirement: 删除废弃的 logistics 包
删除 `com.motiveschina.erp.domain.shipment.logistics` 包：
- `LogisticsAcceptance.java`
- `LogisticsAcceptanceRepository.java`
- `LogisticsAcceptanceStatus.java`
- `LogisticsFee.java`
- `LogisticsFeeRepository.java`

## REMOVED Requirements

### Requirement: LogisticsAcceptance 相关功能
**Reason**: 已被 ShipmentOrder 替代，结算粒度改为一票货物
**Migration**: 所有引用改为 ShipmentOrder

### Requirement: LogisticsFee 相关功能
**Reason**: 已被 ShipmentFee 替代
**Migration**: 所有引用改为 ShipmentFee