# Tasks

- [x] Task 1: 修改 ExportOrderStatus 枚举
  - [x] SubTask 1.1: 增加 SUBMITTED、COMPLETED 状态
  - [x] SubTask 1.2: 删除 EFFECTIVE 状态
  - [x] SubTask 1.3: 增加 isSubmitted()、isCompleted() 方法

- [x] Task 2: 修改 ExportOrder 实体
  - [x] SubTask 2.1: 删除 exportProgress 字段
  - [x] SubTask 2.2: 修改 submit() 方法：使用 SUBMITTED 替代 EFFECTIVE
  - [x] SubTask 2.3: 修改 revoke() 方法：使用 SUBMITTED 替代 EFFECTIVE
  - [x] SubTask 2.4: 删除 assignToCustomsAcceptance() 方法
  - [x] SubTask 2.5: 删除 unassignCustomsAcceptance() 方法
  - [x] SubTask 2.6: 删除 completeCustoms() 方法
  - [x] SubTask 2.7: 删除 uncompleteCustoms() 方法
  - [x] SubTask 2.8: 删除 inferProgressFromMaterials() 方法
  - [x] SubTask 2.9: 删除 inferProgressFromBulks() 方法
  - [x] SubTask 2.10: 增加 complete() 方法：SUBMITTED → COMPLETED

- [x] Task 3: 修改 ExportOrderService
  - [x] SubTask 3.1: 修改 submit() 方法调用
  - [x] SubTask 3.2: 修改 revoke() 方法调用
  - [x] SubTask 3.3: 新增 complete() 方法
  - [x] SubTask 3.4: 删除 exportProgress 相关逻辑

- [x] Task 4: 修改 ExportOrderQuery
  - [x] SubTask 4.1: 删除 exportProgress 字段

- [x] Task 5: 修改 ExportOrderRepository
  - [x] SubTask 5.1: 删除 exportProgress 相关查询方法

- [x] Task 6: 修改 ExportOrderDto
  - [x] SubTask 6.1: 删除 exportProgress 字段

- [x] Task 7: 修改前端枚举
  - [x] SubTask 7.1: ExportOrderStatus.ts 增加 SUBMITTED、COMPLETED，删除 EFFECTIVE

- [x] Task 8: 修改前端 DTO
  - [x] SubTask 8.1: ExportOrderDto.ts 删除 exportProgress 字段

- [x] Task 9: 修改前端页面
  - [x] SubTask 9.1: ExportOrderMgr.vue 删除报关状态列
  - [x] SubTask 9.2: ExportOrderEdit.vue 删除报关状态显示
  - [x] SubTask 9.3: ExportOrderEdit.vue 修改按钮权限逻辑

- [x] Task 10: 检查 MaterialBatch 依赖
  - [x] SubTask 10.1: 检查 MaterialBatch 是否依赖 exportProgress - 是，但语义不同
  - [x] SubTask 10.2: 保留 ExportProgress 枚举供 MaterialBatch 使用

- [x] Task 11: 数据库迁移
  - [x] SubTask 11.1: 创建迁移脚本：根据 export_progress 更新 status
  - [x] SubTask 11.2: 创建迁移脚本：删除 customs_progress 列

- [x] Task 12: 删除 ExportProgress 枚举 - **取消**（MaterialBatch 需要）

- [x] Task 13: 验证
  - [x] SubTask 13.1: 后端编译测试通过 ✅
  - [x] SubTask 13.2: 前端类型检查通过 ✅

# Task Dependencies

- Task 2 依赖 Task 1 ✅
- Task 3 依赖 Task 2 ✅
- Task 4, Task 5, Task 6 可并行 ✅
- Task 7, Task 8 可并行 ✅
- Task 9 依赖 Task 7, Task 8 ✅
- Task 10 可并行 ✅
- Task 11 依赖 Task 1-10 ✅
- Task 12 取消（MaterialBatch 需要保留 ExportProgress）
- Task 13 依赖 Task 1-11 ✅
