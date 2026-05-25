# 订舱中状态编辑权限细化 Spec

## Why

当前 ShipmentOrder 提交后进入 BOOKING（订舱中）状态，船务人员需要录入货物明细的实际信息和已到仓标记，同时可以编辑进仓相关信息（进舱编号、启运港、费用分摊方式、到仓日期、装箱时间）。业务人员只能在 DRAFT 状态编辑全部信息。

## What Changes

- 新增 Action 权限：`editStockInfo`（可入仓权限）
- BOOKING/BOOKED 状态下船务人员可编辑：
  - 进仓相关信息：进舱编号、启运港、费用分摊方式、到仓日期、装箱时间
  - 货物明细实际信息：件数、重量、体积
  - 已到仓标记
- BOOKING/BOOKED 状态下不能新增/删除货物明细
- 订舱费用仅在 BOOKING 及之后状态可编辑（保持不变）

## Impact

- Affected specs: 出货单状态流转、Action 权限机制
- Affected code:
  - `ShipmentOrderAction.java` - 新增 editStockInfo
  - `ShipmentOrderActionChecker.java` - 权限判断逻辑
  - `ShipmentOrderService.java` - save/saveGoods 方法权限校验
  - `ShipmentOrderDto.ts` - 新增 editStockInfo
  - `ShipmentOrderEdit.vue` - 进仓相关字段使用 editStockInfo 权限
  - `ShipmentOrderGoods.vue` - 实际信息和已到仓使用 editStockInfo 权限

## ADDED Requirements

### Requirement: 可入仓权限

系统应在 BOOKING 和 BOOKED 状态下允许船务人员编辑进仓相关信息和货物明细的实际信息。

#### Scenario: BOOKING 状态可入仓
- **GIVEN** 出货单状态为 BOOKING
- **WHEN** 船务人员编辑进舱编号、启运港、费用分摊方式、到仓日期、装箱时间、货物实际信息、已到仓标记
- **THEN** 系统保存数据

#### Scenario: BOOKED 状态可入仓
- **GIVEN** 出货单状态为 BOOKED
- **WHEN** 船务人员编辑进舱编号、启运港、费用分摊方式、到仓日期、装箱时间、货物实际信息、已到仓标记
- **THEN** 系统保存数据

### Requirement: 非草稿状态禁止新增删除货物明细

系统应在非 DRAFT 状态下禁止新增和删除货物明细。

#### Scenario: BOOKING 状态禁止新增货物明细
- **GIVEN** 出货单状态为 BOOKING
- **WHEN** 用户尝试新增货物明细
- **THEN** 系统拒绝操作

#### Scenario: BOOKING 状态禁止删除货物明细
- **GIVEN** 出货单状态为 BOOKING
- **WHEN** 用户尝试删除货物明细
- **THEN** 系统拒绝操作

## MODIFIED Requirements

### Requirement: Action 权限调整

ShipmentOrderAction 权限字段：

| 权限字段 | 语义 | 适用状态 |
|---------|------|---------|
| edit | 编辑基本信息 | DRAFT |
| editEstimatedGoods | 编辑预计信息 | DRAFT, BOOKING |
| editActualGoods | 编辑实际数量 | BOOKING, BOOKED |
| editFees | 编辑订舱费用 | BOOKING, BOOKED |
| editStockInfo | 可入仓（进仓信息+货物实际信息） | BOOKING, BOOKED |

### Requirement: 字段编辑权限矩阵

| 字段 | DRAFT | BOOKING | BOOKED |
|------|-------|---------|--------|
| 基本信息（客户、货物类型等） | 可编辑 | 禁用 | 禁用 |
| 进舱编号 | 可编辑 | 可编辑 | 可编辑 |
| 启运港 | 可编辑 | 可编辑 | 可编辑 |
| 费用分摊方式 | 可编辑 | 可编辑 | 可编辑 |
| 到仓日期 | 可编辑 | 可编辑 | 可编辑 |
| 装箱时间 | 可编辑 | 可编辑 | 可编辑 |
| 货物预计信息 | 可编辑 | 可编辑 | 禁用 |
| 货物实际信息 | 禁用 | 可编辑 | 可编辑 |
| 已到仓标记 | 禁用 | 可编辑 | 可编辑 |
| 订舱费用 | 禁用 | 可编辑 | 可编辑 |
| 新增货物明细 | 可操作 | 禁用 | 禁用 |
| 删除货物明细 | 可操作 | 禁用 | 禁用 |