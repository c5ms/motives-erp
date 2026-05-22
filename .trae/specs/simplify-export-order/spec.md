# 简化 ExportOrder 出口单 Spec

## Why
ExportOrder 的定位需要更加清晰：它是提交具体出口的业务单据，用来做出口报关用的。当前包含了物流相关的信息，导致职责不清晰。需要删除物流相关字段，使其专注于出口报关业务。

## What Changes
- **BREAKING** 删除 ExportOrder 实体的物流相关字段
- **BREAKING** 删除 needCustoms 字段（出口单必须报关）
- **BREAKING** 删除 customsType 字段（出口单必须是出口类型）
- 更新相关 DTO、VO、Query、Service、Converter
- 更新数据库迁移脚本
- 更新前端代码

## Impact
- 受影响模块：shipment（出货模块）
- 受影响代码：
  - 后端：ExportOrder 实体、ExportOrderDto、ExportOrderVo、ExportOrderQuery、ExportOrderService、ExportOrderConverter
  - 前端：ExportOrderDto.ts、ExportOrderEdit.vue、ExportOrderMgr.vue
  - 数据库：export_order 表字段删除

## ADDED Requirements
无

## MODIFIED Requirements

### Requirement: ExportOrder 实体简化
ExportOrder 实体 SHALL 只保留出口报关相关的属性，删除物流相关字段。

#### Scenario: 删除物流字段
- **WHEN** 重构 ExportOrder 实体
- **THEN** 删除以下字段：shipper、consignee、consigneeAddress、notifier、loadingContact、transportType、containerType、containerQuantity、packingDescription、packingSequence、containerMode、prePackingNo、actualPackingNo

#### Scenario: 删除 needCustoms 字段
- **WHEN** 重构 ExportOrder 实体
- **THEN** 删除 needCustoms 字段，出口单必须报关

#### Scenario: 删除 customsType 字段
- **WHEN** 重构 ExportOrder 实体
- **THEN** 删除 customsType 字段，出口单必须是出口类型

#### Scenario: 保留报关字段
- **WHEN** 重构 ExportOrder 实体
- **THEN** 保留以下报关相关字段：buyer、seller、businessMode、customMaster、ieCustom、departureCountry、destinationCountry、customsDate、totalGrossWeight、totalNetWeight、totalCarton、totalVolume、totalValue

### Requirement: ExportOrder 定位明确
ExportOrder SHALL 定位为出口报关单据，不再承担物流管理职责。

#### Scenario: 出口报关专用
- **WHEN** 用户创建出口单
- **THEN** 系统生成用于出口报关的单据

#### Scenario: 必须报关
- **WHEN** 出口单提交
- **THEN** 系统自动进入报关流程，无需判断 needCustoms

## REMOVED Requirements

### Requirement: 物流管理功能
**Reason**: ExportOrder 不再承担物流管理职责，物流管理由 ShipmentOrder 负责
**Migration**: 物流相关字段迁移到 ShipmentOrder 实体

### Requirement: 是否需要报关判断
**Reason**: 出口单必须报关，无需判断
**Migration**: 删除 needCustoms 字段，默认所有出口单都需要报关

### Requirement: 报关类型选择
**Reason**: 出口单必须是出口类型，无需选择
**Migration**: 删除 customsType 字段，默认为 EXPORT
