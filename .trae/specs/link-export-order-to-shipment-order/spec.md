# ExportOrder 关联 ShipmentOrder Spec

## Why
出口单（ExportOrder）需要关联出货单（ShipmentOrder），建立业务关联关系，确保出口报关业务基于出货单进行。

## What Changes
- ExportOrder 实体添加 ShipmentOrder 关联字段
- ExportOrderDto 添加 shipmentOrderId 和 shipmentOrderVo 字段
- ExportOrderConverter 补平外键字段
- ExportOrderService 提交时校验必须关联出货单
- ExportOrderEdit.vue 添加出货单选择器
- 数据库迁移脚本添加外键列

## Impact
- 受影响模块：shipment（出货模块）
- 受影响代码：
  - 后端：ExportOrder 实体、ExportOrderDto、ExportOrderConverter、ExportOrderService
  - 前端：ExportOrderDto.ts、ExportOrderEdit.vue
  - 数据库：export_order 表添加 shipment_order_id 列

## ADDED Requirements

### Requirement: ExportOrder 关联 ShipmentOrder
ExportOrder 实体 SHALL 关联一个 ShipmentOrder，建立出口报关与出货的业务关联。

#### Scenario: 编辑时选择出货单
- **WHEN** 用户编辑出口单
- **THEN** 系统提供出货单选择器，用户可选择关联的出货单

#### Scenario: 提交时校验必须填
- **WHEN** 用户提交出口单
- **THEN** 系统校验必须关联出货单，否则拒绝提交

#### Scenario: 显示出货单信息
- **WHEN** 用户查看出口单详情
- **THEN** 系统显示关联的出货单编号和基本信息

### Requirement: 数据库外键约束
export_order 表 SHALL 添加 shipment_order_id 外键列，关联 shipment_order 表。

#### Scenario: 外键约束
- **WHEN** 创建或更新出口单
- **THEN** 数据库外键约束确保关联的出货单存在

## MODIFIED Requirements
无

## REMOVED Requirements
无
