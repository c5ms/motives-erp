# Tasks

## 第一阶段：删除拆分功能

- [x] Task 1: 删除后端拆分排产功能
  - [x] 删除 `ProductionManager.createEmptySchedule` 方法
  - [x] 删除 `ProductionScheduleService.createEmptySchedule` 方法
  - [x] 删除 `ProductionScheduleController.createEmptySchedule` API

- [x] Task 2: 删除前端拆分排产功能
  - [x] 删除 `productionScheduleApi.createEmptySchedule` 方法
  - [x] 删除 `ProductionScheduleMgr.vue` 中的拆分按钮和处理方法

## 第二阶段：修改实体关系

- [x] Task 3: 修改 BulkOrder 实体
  - [x] 新增 `productionSchedule` 字段（`@OneToOne` 关联）
  - [x] 添加 getter/setter

- [x] Task 4: 修改 ProductionSchedule 实体
  - [x] 将 `bulkOrder` 字段从 `@ManyToOne` 改为 `@OneToOne`

- [x] Task 5: 修改 ProductionScheduleRepository
  - [x] `findByBulkOrderId` 返回类型从 `List` 改为 `Optional`
  - [x] 删除 `countByBulkOrderId` 方法

## 第三阶段：简化业务逻辑

- [x] Task 6: 修改 ProductionManager
  - [x] 简化 `syncOrderScheduleProgress` 方法（单个排产处理）
  - [x] 简化 `createScheduleForOrder` 方法

- [x] Task 7: 修改 ProductionScheduleService
  - [x] 删除 `deleteSchedule` 中的 `countByBulkOrderId` 校验
  - [x] 修改 `listByBulkOrderId` 返回类型为 `Optional<ProductionScheduleDto>`

- [x] Task 8: 修改 BulkOrderService
  - [x] 简化 `revoke` 方法中的排产判断逻辑

- [x] Task 9: 修改 MaterialCalculator
  - [x] 简化物料需求计算逻辑（单个排产处理）

- [x] Task 10: 修改 BulkOrderConverter
  - [x] 简化 `enrichScheduleSummary` 方法（单个排产处理）

- [x] Task 11: 修改 MaterialRequestService
  - [x] 简化 `getReceiveFactories` 方法（单个排产处理）

- [x] Task 12: 修改 ProductionScheduleController
  - [x] 修改 `listByBulkOrderId` 返回类型

## 第四阶段：前端适配

- [x] Task 13: 修改前端 API 和类型
  - [x] 修改 `productionScheduleApi.listByBulkOrderId` 返回类型
  - [x] 更新相关 DTO 类型定义

## 第五阶段：数据库迁移

- [x] Task 14: 创建数据库迁移脚本
  - [x] 新增 `bulk_order.production_schedule_id` 字段
  - [x] 添加唯一约束
  - [x] 迁移现有数据

## 第六阶段：验证

- [x] Task 15: 运行后端测试
  - [x] 执行 `./mvnw test` 确保测试通过

- [x] Task 16: 运行前端类型检查
  - [x] 执行 `npm run typecheck` 确保类型正确

# Task Dependencies
- Task 1 ~ Task 2 可并行执行
- Task 3 ~ Task 5 可并行执行（但依赖 Task 1 完成）
- Task 6 ~ Task 12 可并行执行（依赖 Task 3 ~ Task 5 完成）
- Task 13 依赖 Task 1 ~ Task 2 完成
- Task 14 依赖 Task 3 ~ Task 12 完成
- Task 15 ~ Task 16 依赖所有其他任务完成
