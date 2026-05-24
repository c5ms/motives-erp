# 出货单状态流转 Spec

## Why

当前出货单状态过于简化（DRAFT → EFFECTIVE → COMPLETED），缺少"已订舱"和"已发货"的中间状态，无法清晰表达物流人员与业务人员的协作分工。

## What Changes

- 状态枚举新增 BOOKED（已订舱）、SHIPPED（已发货）
- 标记已订舱时进舱编号必填校验
- 预计数量保存时必填校验
- 实际数量仅在 BOOKED 状态可编辑
- **BREAKING**: 移除 EFFECTIVE 状态，改为 BOOKED

## Impact

- Affected specs: 出货单状态流转、出口单创建条件
- Affected code:
  - `ShipmentOrderStatus.java` - 状态枚举修改
  - `ShipmentOrderService.java` - markBooked/save/saveGoods 方法修改
  - `ShipmentOrderEdit.vue` - 按钮权限、字段编辑权限
  - `ShipmentOrderGoods.vue` - 预计/实际数量编辑权限

## ADDED Requirements

### Requirement: 出货单状态流转

系统应支持出货单状态从 DRAFT → BOOKED → SHIPPED 的单向流转。

#### Scenario: 业务人员创建出货单
- **GIVEN** 业务人员需要发起出货
- **WHEN** 业务人员录入出货日期、预计数量并保存
- **THEN** 出货单状态为 DRAFT
- **AND** 系统生成走货发票号

#### Scenario: 物流人员标记已订舱
- **GIVEN** 出货单状态为 DRAFT
- **WHEN** 物流人员录入进舱编号并点击"标记已订舱"
- **THEN** 出货单状态变为 BOOKED
- **AND** 进舱编号必填校验通过

#### Scenario: 物流人员录入实际数量
- **GIVEN** 出货单状态为 BOOKED
- **WHEN** 物流人员录入实际数量、实际重量、实际体积
- **THEN** 系统保存实际数据
- **AND** 状态仍为 BOOKED

#### Scenario: 物流人员标记已发货
- **GIVEN** 出货单状态为 BOOKED
- **WHEN** 物流人员点击"标记已发货"
- **THEN** 出货单状态变为 SHIPPED
- **AND** 物料批次出运进度更新为 COMPLETED

#### Scenario: 业务人员创建出口单
- **GIVEN** 出货单状态为 SHIPPED
- **WHEN** 业务人员点击"创建出口单"
- **THEN** 创建出口单并关联出货单

### Requirement: 进舱编号必填校验

系统应在标记已订舱时校验进舱编号。

#### Scenario: 进舱编号未填写
- **GIVEN** 出货单状态为 DRAFT
- **WHEN** 进舱编号为空，物流人员点击"标记已订舱"
- **THEN** 系统提示"请填写进舱编号"
- **AND** 状态保持 DRAFT

### Requirement: 预计数量必填校验

系统应在保存出货单时校验预计数量。

#### Scenario: 预计数量未填写
- **GIVEN** 业务人员创建出货单
- **WHEN** 预计数量为空，点击保存
- **THEN** 系统提示"请填写预计数量"
- **AND** 不保存出货单

### Requirement: 实际数量编辑权限

系统应根据状态控制实际数量的编辑权限。

#### Scenario: DRAFT 状态编辑实际数量
- **GIVEN** 出货单状态为 DRAFT
- **WHEN** 用户尝试编辑实际数量
- **THEN** 实际数量字段禁用

#### Scenario: BOOKED 状态编辑实际数量
- **GIVEN** 出货单状态为 BOOKED
- **WHEN** 用户编辑实际数量
- **THEN** 实际数量字段可编辑

## MODIFIED Requirements

### Requirement: 出货单状态枚举

状态枚举应从 DRAFT/EFFECTIVE/COMPLETED 改为 DRAFT/BOOKED/SHIPPED。

| 原状态 | 新状态 | 语义 |
|--------|--------|------|
| DRAFT | DRAFT | 草稿 |
| EFFECTIVE | BOOKED | 已订舱 |
| COMPLETED | SHIPPED | 已发货 |

### Requirement: 出口单创建条件

创建出口单的条件应从 `status == EFFECTIVE` 改为 `status == SHIPPED`。

## REMOVED Requirements

### Requirement: EFFECTIVE 状态

**Reason**: 状态语义不清晰，改为 BOOKED（已订舱）更明确

**Migration**: 数据库中 EFFECTIVE 状态数据迁移为 BOOKED