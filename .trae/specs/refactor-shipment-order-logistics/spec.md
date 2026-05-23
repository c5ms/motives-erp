# 重构物流订舱流程规范

## Why
当前系统中，物流订舱职责错误地放在 ExportOrder（出口单）上，导致业务流程不清晰。ShipmentOrder（出货单）应该承担物流订舱职责，ExportOrder 应专注于出口报关。LogisticsAcceptance（物流受理单）功能将被废弃。

## What Changes
- ShipmentOrder 新增 `shipmentProgress` 字段，追踪物流订舱进度
- ShipmentOrder 新增物流订舱相关字段（箱型、箱量、运输方式、包装描述）
- ShipmentOrderService 新增物流订舱状态流转方法（markBooked、markShipped）
- ExportOrder 删除 `logisticsAcceptanceId` 和 `shipmentProgress` 字段
- ExportOrderService 删除相关物流订舱方法
- LogisticsAcceptance 标记为 @Deprecated
- **BREAKING**: ExportOrder 创建时必须关联已订舱的 ShipmentOrder
- **BREAKING**: 物流订舱流程从 ExportOrder 移到 ShipmentOrder

## Impact
- Affected specs: 物流订舱流程、出口报关流程
- Affected code:
  - `ShipmentOrder.java` - 新增字段和状态管理
  - `ShipmentOrderService.java` - 新增物流订舱方法
  - `ExportOrder.java` - 删除物流相关字段
  - `ExportOrderService.java` - 删除物流相关方法
  - `LogisticsAcceptance.java` - 标记过时
  - `MaterialBatch.java` - 状态流转逻辑调整
  - 前端页面调整

## ADDED Requirements

### Requirement: ShipmentOrder 物流订舱管理
系统应允许物流人员通过 ShipmentOrder 管理物流订舱流程。

#### Scenario: 物流人员标记已订舱
- **WHEN** 物流人员在已生效的出货单上点击"标记已订舱"按钮
- **THEN** ShipmentOrder.shipmentProgress 从 PENDING 变为 ONGOING
- **AND** 系统记录操作日志

#### Scenario: 物流人员标记已发货
- **WHEN** 物流人员在已订舱的出货单上点击"标记已发货"按钮
- **THEN** ShipmentOrder.shipmentProgress 从 ONGOING 变为 COMPLETED
- **AND** 关联的 MaterialBatch.shipmentProgress 变为 COMPLETED
- **AND** 系统记录操作日志

### Requirement: ExportOrder 创建前置条件
系统应确保只有已订舱的出货单才能创建出口单。

#### Scenario: 创建出口单时校验订舱状态
- **WHEN** 用户创建 ExportOrder 并关联 ShipmentOrder
- **THEN** 系统校验 ShipmentOrder.shipmentProgress 必须为 ONGOING
- **IF** 校验失败
- **THEN** 系统拒绝创建并提示"只有已订舱的出货单才能创建出口单"

### Requirement: 进舱编号直接编辑
系统应允许物流人员直接编辑进舱编号，无需单独按钮。

#### Scenario: 物流人员编辑进舱编号
- **WHEN** 物流人员在出货单编辑页面修改进舱编号
- **AND** 点击保存
- **THEN** 系统保存进舱编号到 ShipmentOrder.loadingNo
- **AND** 无需改变 ShipmentOrder.shipmentProgress

## MODIFIED Requirements

### Requirement: MaterialBatch 状态流转
系统应在 ShipmentOrder 物流状态变化时同步更新 MaterialBatch 状态。

#### Scenario: 添加物料批次到出口单
- **WHEN** 用户将 MaterialBatch 添加到 ExportOrder
- **THEN** MaterialBatch.shipmentProgress 设置为 PENDING（待出运）
- **AND** MaterialBatch.exportProgress 设置为 PENDING（待出口）

#### Scenario: 物流人员标记已发货
- **WHEN** 物流人员标记 ShipmentOrder 为已发货
- **THEN** 关联 ExportOrder 的所有 MaterialBatch.shipmentProgress 变为 COMPLETED

## REMOVED Requirements

### Requirement: ExportOrder 物流订舱管理
**Reason**: 物流订舱职责移到 ShipmentOrder
**Migration**:
- ExportOrder.logisticsAcceptanceId 字段删除
- ExportOrder.shipmentProgress 字段删除
- ExportOrder.assignTo() 方法删除
- ExportOrder.unassignDelivery() 方法删除
- ExportOrder.completeDelivery() 方法删除

### Requirement: LogisticsAcceptance 功能
**Reason**: 物流订舱流程简化，直接通过 ShipmentOrder 操作
**Migration**:
- LogisticsAcceptance 标记为 @Deprecated
- 保留代码但不推荐使用
- 新业务流程不再使用 LogisticsAcceptance

## 技术约束

### 约束1: 不使用领域方法
- 所有业务逻辑在 Service 层处理
- Domain 实体仅包含 getter/setter 和简单的校验方法
- 状态流转逻辑在 Service 中实现

### 约束2: 前端交互简化
- 进舱编号通过普通输入框编辑
- "标记已订舱"、"标记已发货"按钮控制状态流转
- 按钮显示条件基于 ShipmentOrder.shipmentProgress

### 约束3: 数据库迁移
- 新增字段必须有默认值
- 删除字段前需确认无业务依赖
- 提供数据迁移脚本
