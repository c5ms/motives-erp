# Tasks

## 后端重构任务

- [ ] Task 1: 修改 ExportOrder 实体
  - [ ] SubTask 1.1: 删除物流相关字段（shipper、consignee、consigneeAddress、notifier、loadingContact、transportType、containerType、containerQuantity、packingDescription、packingSequence、containerMode、prePackingNo、actualPackingNo）
  - [ ] SubTask 1.2: 删除 needCustoms 字段
  - [ ] SubTask 1.3: 删除 customsType 字段
  - [ ] SubTask 1.4: 更新 determineBusinessMode() 方法（移除 customsType 判断）
  - [ ] SubTask 1.5: 更新 inferProgressFromMaterials() 和 inferProgressFromBulks() 方法（移除 needCustoms 判断）

- [ ] Task 2: 修改 ExportOrderDto
  - [ ] SubTask 2.1: 删除物流相关字段
  - [ ] SubTask 2.2: 删除 needCustoms 字段
  - [ ] SubTask 2.3: 删除 customsType 字段

- [ ] Task 3: 修改 ExportOrderVo
  - [ ] SubTask 3.1: 删除物流相关字段
  - [ ] SubTask 3.2: 删除 needCustoms 字段
  - [ ] SubTask 3.3: 删除 customsType 字段

- [ ] Task 4: 修改 ExportOrderQuery
  - [ ] SubTask 4.1: 删除 customsType 查询条件

- [ ] Task 5: 修改 ExportOrderConverter
  - [ ] SubTask 5.1: 更新 toDto() 方法（移除物流字段拷贝）
  - [ ] SubTask 5.2: 更新 toQueryResult() 方法（移除物流字段拷贝）

- [ ] Task 6: 修改 ExportOrderService
  - [ ] SubTask 6.1: 更新 save() 方法（移除物流字段处理、needCustoms 处理、customsType 处理）
  - [ ] SubTask 6.2: 更新 submit() 方法（移除 needCustoms 相关逻辑）
  - [ ] SubTask 6.3: 更新 validateRequiredFieldsBeforeSubmit() 方法（移除 customsType 校验）
  - [ ] SubTask 6.4: 更新 validateSellerConsistencyBeforeSubmit() 方法（移除 customsType 判断）

- [ ] Task 7: 修改 ExportOrderController
  - [ ] SubTask 7.1: 检查并更新 API 接口（移除物流字段相关处理）

- [ ] Task 8: 修改相关 Service 和 Manager
  - [ ] SubTask 8.1: 检查 PriceCalculator（移除 needCustoms 相关逻辑）
  - [ ] SubTask 8.2: 检查 LogisticsAcceptanceService（移除物流字段处理）
  - [ ] SubTask 8.3: 检查 CustomsAcceptanceService（移除 customsType 处理）

- [ ] Task 9: 创建数据库迁移脚本
  - [ ] SubTask 9.1: 删除 export_order 表的物流相关字段
  - [ ] SubTask 9.2: 删除 need_customs 字段
  - [ ] SubTask 9.3: 删除 customs_type 字段

## 前端重构任务

- [ ] Task 10: 修改前端 Model 层
  - [ ] SubTask 10.1: 修改 ExportOrderDto.ts（删除物流字段、needCustoms、customsType）
  - [ ] SubTask 10.2: 修改 ExportOrderQuery.ts（删除 customsType 查询条件）

- [ ] Task 11: 修改前端页面组件
  - [ ] SubTask 11.1: 修改 ExportOrderEdit.vue（删除物流字段表单、needCustoms 复选框、customsType 选择器）
  - [ ] SubTask 11.2: 修改 ExportOrderMgr.vue（删除 customsType 查询条件、删除物流字段列）

## 测试任务

- [ ] Task 12: 后端测试
  - [ ] SubTask 12.1: 运行 `./mvnw test` 确保测试通过

- [ ] Task 13: 前端测试
  - [ ] SubTask 13.1: 运行 `npm run typecheck` 确保类型正确

# Task Dependencies
- Task 2-8 依赖 Task 1（实体修改）
- Task 9 依赖 Task 1（实体修改）
- Task 10-11 依赖 Task 2-3（DTO/VO 修改）
- Task 12-13 依赖 Task 1-11（所有代码修改）
