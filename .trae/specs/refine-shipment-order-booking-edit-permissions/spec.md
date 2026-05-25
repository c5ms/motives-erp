# 订舱中状态编辑权限细化 Spec

## Why

当前 ShipmentOrder 提交后进入 BOOKING（订舱中）状态，船务人员需要编辑部分基本信息和录入实际货物数据，但权限控制不够细化，无法区分业务人员和船务人员的编辑范围。

## What Changes

- 新增 Action 权限：`editBookingInfo`（编辑订舱基本信息）、`editFees`（编辑订舱费用）
- BOOKING 状态下船务人员可编辑：进舱编号、启运港、费用分摊方式
- 订舱费用仅在 BOOKING 及之后状态可编辑
- 货物明细实际信息（件数、重量、体积）在 BOOKING 状态可编辑
- 已到仓标记在 BOOKING 状态可编辑

## Impact

- Affected specs: 出货单状态流转、Action 权限机制
- Affected code:
  - `ShipmentOrderAction.java` - 新增权限字段
  - `ShipmentOrderActionChecker.java` - 权限判断逻辑
  - `ShipmentOrderDto.java` - 新增权限字段
  - `ShipmentOrderService.java` - save/saveGoods/saveFees 方法权限校验
  - `ShipmentOrderEdit.vue` - 字段编辑权限控制
  - `ShipmentOrderGoods.vue` - 实际信息编辑权限
  - `ShipmentOrderFees.vue` - 费用编辑权限

## ADDED Requirements

### Requirement: 订舱基本信息编辑权限

系统应在 BOOKING 状态下允许船务人员编辑部分基本信息。

#### Scenario: 船务人员编辑订舱基本信息
- **GIVEN** 出货单状态为 BOOKING
- **WHEN** 船务人员编辑进舱编号、启运港、费用分摊方式
- **THEN** 系统保存修改
- **AND** 其他基本信息字段禁用

#### Scenario: 业务人员不可编辑订舱基本信息
- **GIVEN** 出货单状态为 BOOKING
- **WHEN** 业务人员尝试编辑客户、货物类型等字段
- **THEN** 这些字段禁用

### Requirement: 订舱费用编辑权限

系统应在 BOOKING 及之后状态允许编辑订舱费用，DRAFT 状态不可编辑。

#### Scenario: DRAFT 状态编辑订舱费用
- **GIVEN** 出货单状态为 DRAFT
- **WHEN** 用户尝试编辑订舱费用
- **THEN** 费用编辑功能禁用

#### Scenario: BOOKING 状态编辑订舱费用
- **GIVEN** 出货单状态为 BOOKING
- **WHEN** 船务人员编辑订舱费用
- **THEN** 费用编辑功能可用

### Requirement: 货物明细实际信息编辑权限

系统应在 BOOKING 状态下允许船务人员编辑货物明细的实际信息。

#### Scenario: BOOKING 状态编辑实际信息
- **GIVEN** 出货单状态为 BOOKING
- **WHEN** 船务人员编辑实际件数、实际重量、实际体积
- **THEN** 系统保存实际数据

#### Scenario: BOOKING 状态标记已到仓
- **GIVEN** 出货单状态为 BOOKING
- **WHEN** 船务人员勾选"已到仓"
- **THEN** 系统保存已到仓标记

## MODIFIED Requirements

### Requirement: Action 权限扩展

ShipmentOrderAction 应新增以下权限字段：

| 权限字段 | 语义 | 适用状态 |
|---------|------|---------|
| editBookingInfo | 编辑订舱基本信息 | BOOKING |
| editFees | 编辑订舱费用 | BOOKING, BOOKED |
| editActualGoods | 编辑货物实际信息 | BOOKING, BOOKED |

### Requirement: 字段编辑权限矩阵

| 字段 | DRAFT | BOOKING | BOOKED | SHIPPED |
|------|-------|---------|--------|---------|
| 客户 | 可编辑 | 禁用 | 禁用 | 禁用 |
| 货物类型 | 可编辑 | 禁用 | 禁用 | 禁用 |
| 走货发票号 | 可编辑 | 禁用 | 禁用 | 禁用 |
| 走货船期 | 可编辑 | 禁用 | 禁用 | 禁用 |
| 收料工厂 | 可编辑 | 禁用 | 禁用 | 禁用 |
| 进舱编号 | 禁用 | 可编辑 | 禁用 | 禁用 |
| 启运港 | 可编辑 | 可编辑 | 禁用 | 禁用 |
| 费用分摊方式 | 可编辑 | 可编辑 | 禁用 | 禁用 |
| 订舱费用 | 禁用 | 可编辑 | 可编辑 | 禁用 |
| 货物预计信息 | 可编辑 | 可编辑 | 禁用 | 禁用 |
| 货物实际信息 | 禁用 | 可编辑 | 可编辑 | 禁用 |
| 已到仓标记 | 禁用 | 可编辑 | 可编辑 | 禁用 |

## REMOVED Requirements

无移除需求。