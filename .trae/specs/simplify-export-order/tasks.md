# Tasks

## 后端重构任务

- [x] Task 1: 修改 ExportOrder 实体
  - [x] SubTask 1.1: 删除物流相关字段（shipper、consignee、consigneeAddress、notifier、loadingContact、transportType、containerType、containerQuantity、packingDescription、packingSequence、containerMode、prePackingNo、actualPackingNo）
  - [x] SubTask 1.2: 删除 needCustoms 字段
  - [x] SubTask 1.3: 删除 customsType 字段
  - [x] SubTask 1.4: 更新 determineBusinessMode() 方法（移除 customsType 判断）
  - [x] SubTask 1.5: 更新 inferProgressFromMaterials() 和 inferProgressFromBulks() 方法（移除 needCustoms 判断）

- [x] Task 2: 修改 ExportOrderDto
  - [x] SubTask 2.1: 删除物流相关字段
  - [x] SubTask 2.2: 删除 needCustoms 字段
  - [x] SubTask 2.3: 删除 customsType 字段

- [x] Task 3: 修改 ExportOrderVo
  - [x] SubTask 3.1: 删除物流相关字段
  - [x] SubTask 3.2: 删除 needCustoms 字段
  - [x] SubTask 3.3: 删除 customsType 字段

- [x] Task 4: 修改 ExportOrderQuery
  - [x] SubTask 4.1: 删除 customsType 查询条件

- [x] Task 5: 修改 ExportOrderConverter
  - [x] SubTask 5.1: 更新 toDto() 方法（移除物流字段拷贝）
  - [x] SubTask 5.2: 更新 toQueryResult() 方法（移除物流字段拷贝）

- [x] Task 6: 修改 ExportOrderService
  - [x] SubTask 6.1: 更新 save() 方法（移除物流字段处理、needCustoms 处理、customsType 处理）
  - [x] SubTask 6.2: 更新 submit() 方法（移除 needCustoms 相关逻辑）
  - [x] SubTask 6.3: 更新 validateRequiredFieldsBeforeSubmit() 方法（移除 customsType 校验）
  - [x] SubTask 6.4: 更新 validateSellerConsistencyBeforeSubmit() 方法（移除 customsType 判断）

- [x] Task 7: 修改 ExportOrderController
  - [x] SubTask 7.1: 检查并更新 API 接口（移除物流字段相关处理）

- [x] Task 8: 修改相关 Service 和 Manager
  - [x] SubTask 8.1: 检查 PriceCalculator（移除 needCustoms 相关逻辑）
  - [x] SubTask 8.2: 检查 LogisticsAcceptanceService（移除物流字段处理）
  - [x] SubTask 8.3: 检查 CustomsAcceptanceService（移除 customsType 处理）

- [x] Task 9: 创建数据库迁移脚本
  - [x] SubTask 9.1: 删除 export_order 表的物流相关字段
  - [x] SubTask 9.2: 删除 need_customs 字段
  - [x] SubTask 9.3: 删除 customs_type 字段

## 前端重构任务

- [x] Task 10: 修改前端 Model 层
  - [x] SubTask 10.1: 修改 ExportOrderDto.ts（删除物流字段、needCustoms、customsType）
  - [x] SubTask 10.2: 修改 ExportOrderQuery.ts（删除 customsType 查询条件）

- [x] Task 11: 修改前端页面组件
  - [x] SubTask 11.1: 修改 ExportOrderEdit.vue（删除物流字段表单、needCustoms 复选框、customsType 选择器）
  - [x] SubTask 11.2: 修改 ExportOrderMgr.vue（删除 customsType 查询条件、删除物流字段列）

## 测试任务

- [x] Task 12: 后端测试
  - [x] SubTask 12.1: 运行 `./mvnw test` 确保测试通过

- [x] Task 13: 前端测试
  - [x] SubTask 13.1: 运行 `npm run typecheck` 确保类型正确

# Task Dependencies
- Task 2-8 依赖 Task 1（实体修改）
- Task 9 依赖 Task 1（实体修改）
- Task 10-11 依赖 Task 2-3（DTO/VO 修改）
- Task 12-13 依赖 Task 1-11（所有代码修改）
