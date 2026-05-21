# Tasks

- [x] Task 1: 删除后端 supplierCustoms 属性
  - [x] SubTask 1.1: 删除 MaterialShipment.java 中的 supplierCustoms 字段
  - [x] SubTask 1.2: 删除 MaterialShipmentDto.java 中的 supplierCustoms 字段

- [x] Task 2: 删除前端 supplierCustoms 属性和展示
  - [x] SubTask 2.1: 删除 MaterialShipmentDto.ts 中的 supplierCustoms 字段
  - [x] SubTask 2.2: 删除 DeliveryRequestMaterials.vue 中的"供应商自报关"列
  - [x] SubTask 2.3: 删除 CustomsDeclarationShipments.vue 中的"供应商自报关"列
  - [x] SubTask 2.4: 删除 DeliveryBookingShipments.vue 中的"供应商自报关"列

- [x] Task 3: 创建数据库迁移脚本
  - [x] SubTask 3.1: 创建 Flyway 迁移脚本删除 supplier_customs 列

- [x] Task 4: 验证
  - [x] SubTask 4.1: 运行后端测试 `./mvnw test`（通过）
  - [x] SubTask 4.2: 运行前端类型检查 `npm run typecheck`（通过）

# Task Dependencies
- Task 2 依赖 Task 1（DTO 删除后前端才能删除）
- Task 3 可与 Task 1、Task 2 并行
- Task 4 依赖 Task 1、Task 2、Task 3 完成