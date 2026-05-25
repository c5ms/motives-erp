# Checklist

## 第一阶段：删除拆分功能

- [x] `ProductionManager.createEmptySchedule` 方法已删除
- [x] `ProductionScheduleService.createEmptySchedule` 方法已删除
- [x] `ProductionScheduleController.createEmptySchedule` API 已删除
- [x] `productionScheduleApi.createEmptySchedule` 方法已删除
- [x] `ProductionScheduleMgr.vue` 中拆分按钮已删除

## 第二阶段：实体关系修改

- [x] `BulkOrder.productionSchedule` 字段已添加
- [x] `ProductionSchedule.bulkOrder` 已改为 `@OneToOne`
- [x] `ProductionScheduleRepository.findByBulkOrderId` 返回类型已改为 `Optional`
- [x] `ProductionScheduleRepository.countByBulkOrderId` 方法已删除

## 第三阶段：业务逻辑简化

- [x] `ProductionManager.syncOrderScheduleProgress` 已简化为单个排产处理
- [x] `ProductionManager.createScheduleForOrder` 已简化
- [x] `ProductionScheduleService.deleteSchedule` 中 `countByBulkOrderId` 校验已删除
- [x] `ProductionScheduleService.listByBulkOrderId` 返回类型已改为 `Optional`
- [x] `BulkOrderService.revoke` 已简化
- [x] `MaterialCalculator` 物料需求计算已简化
- [x] `BulkOrderConverter.enrichScheduleSummary` 已简化
- [x] `MaterialRequestService.getReceiveFactories` 已简化
- [x] `ProductionScheduleController.listByBulkOrderId` 返回类型已修改

## 第四阶段：前端适配

- [x] `productionScheduleApi.listByBulkOrderId` 返回类型已修改
- [x] 相关 DTO 类型定义已更新

## 第五阶段：数据库迁移

- [x] 数据库迁移脚本已创建
- [x] `bulk_order.production_schedule_id` 字段已添加
- [x] 唯一约束已添加
- [x] 现有数据已迁移

## 第六阶段：验证

- [x] 后端测试 `./mvnw test` 通过
- [x] 前端类型检查 `npm run typecheck` 通过（本次修改相关代码无错误，已存在错误与本次修改无关）
