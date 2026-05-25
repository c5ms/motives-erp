# Tasks

## 后端 Domain 层任务

- [x] Task 1: MaterialReceipt 新增 customsProgress 属性
  - [x] Task 1.1: 在 `MaterialReceipt.java` 添加 `customsProgress` 属性（CustomsProgress 枚举，默认值 NA）
  - [x] Task 1.2: 编译验证

## 后端 Application 层任务

- [x] Task 2: 更新 MaterialReceiptDto
  - [x] Task 2.1: 在 `MaterialReceiptDto.java` 添加 `customsProgress` 字段
  - [x] Task 2.2: 编译验证

- [x] Task 3: 更新 MaterialReceiptConverter
  - [x] Task 3.1: 在 `MaterialReceiptConverter.java` 的 `toDto()` 方法中添加 `customsProgress` 映射
  - [x] Task 3.2: 编译验证

- [x] Task 4: CustomsDeclarationService 添加同步逻辑
  - [x] Task 4.1: 在 `addDeliveryRequests()` 方法中，添加 MaterialReceipt.customsProgress 同步逻辑（设置为 ONGOING）
  - [x] Task 4.2: 在 `removeDeliveryRequest()` 方法中，添加 MaterialReceipt.customsProgress 同步逻辑（设置为 PENDING）
  - [x] Task 4.3: 在 `submit()` 方法中，添加 MaterialReceipt.customsProgress 同步逻辑（设置为 COMPLETED）
  - [x] Task 4.4: 在 `revoke()` 方法中，添加 MaterialReceipt.customsProgress 同步逻辑（设置为 ONGOING）
  - [x] Task 4.5: 编译验证

- [x] Task 5: DeliveryRequestService 添加同步逻辑
  - [x] Task 5.1: 在 `removeMaterialShipment()` 方法中，添加 MaterialReceipt.customsProgress 回退逻辑（设置为 NA）
  - [x] Task 5.2: 编译验证

- [x] Task 6: 后端测试验证
  - [x] Task 6.1: 运行 `./mvnw test` 确保测试通过

## 数据库迁移任务

- [x] Task 7: 创建 Flyway 迁移脚本
  - [x] Task 7.1: 创建迁移脚本添加 `material_receipt.customs_progress` 列
  - [x] Task 7.2: 编写历史数据迁移 SQL（根据 DeliveryRequest.customsProgress 设置初始值）
  - [x] Task 7.3: 验证迁移脚本

## 前端任务

- [x] Task 8: 更新前端 DTO
  - [x] Task 8.1: 在 `MaterialReceiptDto.ts` 添加 `customsProgress` 字段
  - [x] Task 8.2: 运行 `npm run typecheck` 验证

- [x] Task 9: 更新前端页面
  - [x] Task 9.1: 在 `MaterialReceiptEdit.vue` 显示报关状态
  - [x] Task 9.2: 在 `MaterialReceiptMgr.vue` 显示报关状态列
  - [x] Task 9.3: 运行 `npm run typecheck` 验证

# Task Dependencies

- Task 2 依赖 Task 1（需要 Domain 层先完成）
- Task 3 依赖 Task 2
- Task 4 依赖 Task 1
- Task 5 依赖 Task 1
- Task 6 依赖 Task 1-5
- Task 7 依赖 Task 6（测试通过后执行数据库迁移）
- Task 8 依赖 Task 2（需要后端 DTO 先完成）
- Task 9 依赖 Task 8