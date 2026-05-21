# Tasks

- [x] Task 1: 前端删除申报要素组件和引用
  - [x] SubTask 1.1: 删除 ShipmentOrderElements.vue 组件
  - [x] SubTask 1.2: 删除 ShipmentOrderEdit.vue 中对 ShipmentOrderElements 的引用
  - [x] SubTask 1.3: 删除 shipmentOrderApi.ts 中申报要素相关 API
  - [x] SubTask 1.4: 删除 ShipmentOrderBulks.vue 中申报要素编辑功能
  - [x] SubTask 1.5: 删除 ShipmentOrderMaterials.vue 中申报要素编辑功能

- [x] Task 2: 后端删除申报要素相关方法
  - [x] SubTask 2.1: 删除 ShipmentOrderService 中申报要素相关方法
  - [x] SubTask 2.2: 删除 ShipmentOrderController 中申报要素相关 API

- [x] Task 3: 验证功能完整性
  - [x] SubTask 3.1: 运行后端测试 ./mvnw test
  - [x] SubTask 3.2: 运行前端类型检查 npm run typecheck

# Task Dependencies
- Task 2 depends on Task 1
- Task 3 depends on Task 1-2