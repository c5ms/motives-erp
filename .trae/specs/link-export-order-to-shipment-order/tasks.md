# Tasks

## 后端开发任务

- [x] Task 1: 修改 ExportOrder 实体
  - [x] SubTask 1.1: 添加 ShipmentOrder 关联字段（@ManyToOne）
  - [x] SubTask 1.2: 添加数据库列映射（shipment_order_id）

- [x] Task 2: 修改 ExportOrderDto
  - [x] SubTask 2.1: 添加 shipmentOrderId 字段
  - [x] SubTask 2.2: 添加 shipmentOrderVo 字段（嵌套对象）

- [x] Task 3: 创建 ShipmentOrderVo
  - [x] SubTask 3.1: 定义基本信息字段（id、no、loadingNo、customerShortName）

- [x] Task 4: 修改 ExportOrderConverter
  - [x] SubTask 4.1: 补平 shipmentOrderId 字段
  - [x] SubTask 4.2: 构建 shipmentOrderVo 对象

- [x] Task 5: 修改 ExportOrderService
  - [x] SubTask 5.1: 更新 save() 方法（处理出货单关联）
  - [x] SubTask 5.2: 更新 validateRequiredFieldsBeforeSubmit() 方法（添加出货单必填校验）

- [x] Task 6: 创建数据库迁移脚本
  - [x] SubTask 6.1: 添加 shipment_order_id 列到 export_order 表
  - [x] SubTask 6.2: 添加外键约束

## 前端开发任务

- [x] Task 7: 修改前端 Model 层
  - [x] SubTask 7.1: 修改 ExportOrderDto.ts（添加 shipmentOrderId 和 shipmentOrder 字段）

- [x] Task 8: 修改前端页面组件
  - [x] SubTask 8.1: 修改 ExportOrderEdit.vue（添加出货单选择器）

## 测试任务

- [x] Task 9: 后端测试
  - [x] SubTask 9.1: 运行 `./mvnw test` 确保测试通过

- [x] Task 10: 前端测试
  - [x] SubTask 10.1: 运行 `npm run typecheck` 确保类型正确

# Task Dependencies
- Task 2 依赖 Task 3（ShipmentOrderVo 定义）
- Task 4 依赖 Task 2 和 Task 3（Dto 和 Vo 定义）
- Task 5 依赖 Task 1（实体修改）
- Task 6 依赖 Task 1（实体修改）
- Task 8 依赖 Task 7（Model 层修改）
- Task 9-10 依赖 Task 1-8（所有代码修改）
