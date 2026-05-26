# 删除排产明细实体 Spec

## Why
当前一个大货订单只能有一个排产计划（一对一关系已完成），且业务要求全额排产（排产数量 = 订单数量），`ProductionScheduleItem` 实体已无存在必要。删除它可以简化数据模型，减少一张表和一层关联。

## What Changes
- **删除 ProductionScheduleItem 实体**：包括实体类、Repository、DTO
- **移动 deliveredQty 到 BulkOrderItem**：尺码级别的走货数量直接记录在订单明细上
- **修改物料需求关联**：`MaterialRequestItem.productionScheduleItem` 改为关联 `bulkOrderItem`
- **简化排产创建逻辑**：不再创建 items，排产数量直接等于订单总数量
- **简化走货数量汇总**：从 BulkOrderItem 汇总而非 ProductionScheduleItem
- **前端排产页面简化**：删除排产明细表格，排产数量自动显示订单数量

## Impact
- 受影响的模块：生产排产模块、物料需求模块、大货订单模块、走货模块
- 受影响的文件：
  - 后端：约 12 个文件修改，3 个文件删除
  - 前端：约 5 个文件修改，1 个文件删除
  - 数据库：1 个迁移脚本

## REMOVED Requirements

### Requirement: 部分排产功能
**Reason**: 业务要求全额排产，不再支持每个尺码部分排产

**Migration**: 
- 排产数量自动等于订单数量
- 用户无需填写各尺码排产数量

### Requirement: ProductionScheduleItem 实体
**Reason**: 全额排产后，排产明细无独立存在意义

**Migration**:
- `deliveredQty` 移动到 `BulkOrderItem`
- 物料需求关联改为 `bulkOrderItem`

## MODIFIED Requirements

### Requirement: BulkOrderItem 实体
`BulkOrderItem` 实体新增字段：
- `deliveredQty`：已走货数量（从 ProductionScheduleItem 迁移）

新增方法：
- `updateDeliveredQuantity(List<BulkShipment> shipments)`：更新走货数量

### Requirement: ProductionSchedule 实体
`ProductionSchedule` 实体修改：
- 删除 `items` 字段
- 删除 `addItem`、`findItemByBulkOrderItemId`、`removeItemByBulkOrderItemId` 方法
- 修改 `create` 方法：不再创建 items
- 修改 `tidy` 方法：从 BulkOrderItem 汇总 deliveredQty
- 修改 `updateDeliveredQuantity` 方法：从 BulkOrderItem 汇总

### Requirement: MaterialRequestItem 实体
`MaterialRequestItem` 实体修改：
- 删除 `productionScheduleItem` 字段
- 使用已有的 `bulkOrderItem` 字段

### Requirement: MaterialCalculator
`MaterialCalculator.calculateExpectedConsumeQty` 修改：
- 从 `item.getProductionScheduleItem().getDeliveredQty()` 改为 `item.getBulkOrderItem().getDeliveredQty()`

### Requirement: ProductionManager
`ProductionManager` 修改：
- 删除 `productionScheduleItemRepository` 依赖
- 修改 `recalculateDeliveredQuantity`：更新 BulkOrderItem.deliveredQty

### Requirement: ProductionScheduleService
`ProductionScheduleService.saveSchedule` 简化：
- 删除 items 操作逻辑
- 删除物料需求删除逻辑（按 scheduleItemId）

### Requirement: ProductionScheduleDto
`ProductionScheduleDto` 修改：
- 删除 `items` 字段

### Requirement: 前端排产页面
`ProductionScheduler.vue` 简化：
- 删除排产明细表格
- 排产数量直接显示订单总数量

### Requirement: 前端走货页面
`BulkShipmentItems.vue` 修改：
- 从订单明细获取排产数量和已走货数量

## ADDED Requirements

### Requirement: 数据库迁移
系统 SHALL 正确迁移现有数据：
- 将 `production_schedule_item.delivered_qty` 迁移到 `bulk_order_item.delivered_qty`
- 将 `material_request_item.production_schedule_item_id` 关联迁移到 `bulk_order_item_id`
- 删除 `material_request_item.production_schedule_item_id` 字段
- 删除 `production_schedule_item` 表

#### Scenario: 数据迁移正确性
- **WHEN** 执行数据库迁移
- **THEN** 所有尺码的已走货数量正确迁移到订单明细
- **AND** 物料需求关联正确迁移

#### Scenario: 历史数据完整性
- **WHEN** 迁移完成后
- **THEN** 无数据丢失
- **AND** 业务逻辑正常运行
