# Tasks

- [x] Task 1: 后端添加 isShipped 属性
  - [x] SubTask 1.1: 在 ProductionSchedule.java 添加 `isShipped` 字段（Boolean 类型，数据库列名 `is_shipped`）
  - [x] SubTask 1.2: 在 ProductionScheduleDto.java 添加 `isShipped` 字段
  - [x] SubTask 1.3: 在 ProductionScheduleConverter.java 添加字段映射

- [x] Task 2: 前端添加 isShipped 属性和展示
  - [x] SubTask 2.1: 在 ProductionScheduleDto.ts 添加 `isShipped?: boolean` 字段
  - [x] SubTask 2.2: 在 ProductionScheduleMgr.vue 添加"走货"列展示

- [x] Task 3: 创建数据库迁移脚本
  - [x] SubTask 3.1: 创建 Flyway 迁移脚本添加 `is_shipped` 列

- [x] Task 4: 验证
  - [x] SubTask 4.1: 运行后端测试 `./mvnw test`（通过）
  - [x] SubTask 4.2: 运行前端类型检查 `npm run typecheck`（通过）

# Task Dependencies
- Task 2 依赖 Task 1（DTO 删除后前端才能添加）
- Task 3 可与 Task 1、Task 2 并行
- Task 4 依赖 Task 1、Task 2、Task 3 完成