# Tasks

## 第一阶段：后端实体修改

- [x] Task 1: 修改 BulkOrderItem 实体
  - [x] 新增 `deliveredQty` 字段
  - [x] 新增 `updateDeliveredQuantity(List<BulkShipment> shipments)` 方法

- [x] Task 2: 修改 ProductionSchedule 实体
  - [x] 删除 `items` 字段
  - [x] 删除 `addItem`、`findItemByBulkOrderItemId`、`removeItemByBulkOrderItemId` 方法
  - [x] 修改 `create` 方法：不再创建 items，直接设置 scheduleQty
  - [x] 修改 `tidy` 方法：从 BulkOrderItem 汇总 deliveredQty
  - [x] 修改 `updateDeliveredQuantity` 方法

- [x] Task 3: 修改 MaterialRequestItem 实体
  - [x] 删除 `productionScheduleItem` 字段及其 import

## 第二阶段：后端业务逻辑修改

- [x] Task 4: 修改 MaterialCalculator
  - [x] 修改 `calculateExpectedConsumeQty` 方法：从 bulkOrderItem 获取 deliveredQty

- [x] Task 5: 修改 ProductionManager
  - [x] 删除 `productionScheduleItemRepository` 依赖
  - [x] 修改 `recalculateDeliveredQuantity` 方法：更新 BulkOrderItem.deliveredQty

- [x] Task 6: 修改 ProductionScheduleService
  - [x] 删除 `ProductionScheduleItem` 相关 import
  - [x] 简化 `saveSchedule` 方法：删除 items 操作逻辑

- [x] Task 7: 修改 BulkShipmentService
  - [x] 删除 `productionScheduleItemRepository` 依赖

- [x] Task 8: 修改 BulkOrderItem.updateScheduleProgress
  - [x] 删除 `List<ProductionScheduleItem> items` 参数
  - [x] 简化为直接使用 totalQuantity

## 第三阶段：删除后端文件

- [x] Task 9: 删除 ProductionScheduleItem 相关文件
  - [x] 删除 `ProductionScheduleItem.java` 实体
  - [x] 删除 `ProductionScheduleItemRepository.java`
  - [x] 删除 `ProductionScheduleItemDto.java`

- [x] Task 10: 修改 ProductionScheduleConverter
  - [x] 删除 `toBatchDto` 方法
  - [x] 删除 items 转换逻辑

- [x] Task 11: 修改 ProductionScheduleDto
  - [x] 删除 `items` 字段

## 第四阶段：前端修改

- [x] Task 12: 删除前端 DTO 文件
  - [x] 删除 `ProductionScheduleItemDto.ts`

- [x] Task 13: 修改 ProductionScheduleDto.ts
  - [x] 删除 `items` 字段

- [x] Task 14: 修改 ProductionScheduler.vue
  - [x] 删除排产明细表格
  - [x] 排产数量直接显示订单总数量
  - [x] 删除 `ProductionScheduleItemDto` import
  - [x] 删除 `itemRows` 相关逻辑

- [x] Task 15: 修改 BulkShipmentItems.vue
  - [x] 从订单明细获取排产数量和已走货数量
  - [x] 修改 `scheduleItemMap` 为 `orderItemMap`

- [x] Task 16: 修改 BulkShipmentEdit.vue
  - [x] 加载订单明细替代排产明细
  - [x] 修改 `scheduleItems` 为 `bulkOrder`

## 第五阶段：数据库迁移

- [x] Task 17: 创建数据库迁移脚本
  - [x] 新增 `bulk_order_item.delivered_qty` 字段
  - [x] 迁移 `production_schedule_item.delivered_qty` 数据
  - [x] 迁移 `material_request_item.production_schedule_item_id` 关联
  - [x] 删除 `material_request_item.production_schedule_item_id` 字段
  - [x] 删除 `production_schedule_item` 表

## 第六阶段：验证

- [x] Task 18: 运行后端测试
  - [x] 执行 `./mvnw test` 确保测试通过

- [x] Task 19: 运行前端类型检查
  - [x] 执行 `npm run typecheck` 确保类型正确（与本次修改相关的错误已修复）

# Task Dependencies
- Task 1 ~ Task 3 可并行执行
- Task 4 ~ Task 8 可并行执行（依赖 Task 1 ~ Task 3 完成）
- Task 9 ~ Task 11 可并行执行（依赖 Task 4 ~ Task 8 完成）
- Task 12 ~ Task 16 可并行执行（依赖后端修改完成）
- Task 17 依赖所有代码修改完成
- Task 18 ~ Task 19 依赖所有其他任务完成
