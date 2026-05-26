# Checklist

## 第一阶段：后端实体修改

- [x] `BulkOrderItem.deliveredQty` 字段已添加
- [x] `BulkOrderItem.updateDeliveredQuantity` 方法已添加
- [x] `ProductionSchedule.items` 字段已删除
- [x] `ProductionSchedule.create` 方法已简化（不再创建 items）
- [x] `ProductionSchedule.tidy` 方法已修改（从 BulkOrderItem 汇总）
- [x] `MaterialRequestItem.productionScheduleItem` 字段已删除

## 第二阶段：后端业务逻辑修改

- [x] `MaterialCalculator.calculateExpectedConsumeQty` 已修改为使用 bulkOrderItem
- [x] `ProductionManager.recalculateDeliveredQuantity` 已修改为更新 BulkOrderItem
- [x] `ProductionManager` 中 `productionScheduleItemRepository` 依赖已删除
- [x] `ProductionScheduleService.saveSchedule` 已简化（删除 items 操作）
- [x] `BulkShipmentService` 中 `productionScheduleItemRepository` 依赖已删除
- [x] `BulkOrderItem.updateScheduleProgress` 已简化

## 第三阶段：删除后端文件

- [x] `ProductionScheduleItem.java` 已删除
- [x] `ProductionScheduleItemRepository.java` 已删除
- [x] `ProductionScheduleItemDto.java` 已删除
- [x] `ProductionScheduleConverter.toBatchDto` 方法已删除
- [x] `ProductionScheduleDto.items` 字段已删除

## 第四阶段：前端修改

- [x] `ProductionScheduleItemDto.ts` 已删除
- [x] `ProductionScheduleDto.ts` 中 `items` 字段已删除
- [x] `ProductionScheduler.vue` 排产明细表格已删除
- [x] `ProductionScheduler.vue` 排产数量直接显示订单数量
- [x] `BulkShipmentItems.vue` 已改为从订单明细获取数据
- [x] `BulkShipmentEdit.vue` 已改为加载订单明细

## 第五阶段：数据库迁移

- [x] `bulk_order_item.delivered_qty` 字段已添加
- [x] `production_schedule_item.delivered_qty` 数据已迁移
- [x] `material_request_item` 关联已迁移
- [x] `material_request_item.production_schedule_item_id` 字段已删除
- [x] `production_schedule_item` 表已删除

## 第六阶段：验证

- [x] 后端测试 `./mvnw test` 通过
- [x] 前端类型检查 `npm run typecheck` 通过（与本次修改相关的错误已修复）
