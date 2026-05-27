# Tasks

## 后端任务

- [x] Task 1: ShipmentBooking 实体字段调整
  - [x] SubTask 1.1: 添加 businessMode 字段（BusinessMode 枚举）
  - [x] SubTask 1.2: 添加 company 字段（ManyToOne 关联到 Company）
  - [x] SubTask 1.3: 修改 notifier 字段长度从 100 改为 1000
  - [x] SubTask 1.4: 删除 customer 字段
  - [x] SubTask 1.5: 删除 productName、productNameEn 字段
  - [x] SubTask 1.6: 删除 consigneeType、consigneeCustomer、consigneeFactory 字段
  - [x] SubTask 1.7: 删除 totalEstimatedQty、totalEstimatedWeight、totalEstimatedVolume 字段
  - [x] SubTask 1.8: 删除 totalActualQty、totalActualWeight、totalActualVolume 字段
  - [x] SubTask 1.9: 更新 tidy() 方法，根据 businessMode 自动设置 goodType 默认值

- [x] Task 2: 更新 ShipmentBookingDto
  - [x] SubTask 2.1: 添加 businessMode 字段
  - [x] SubTask 2.2: 添加 companyId 和 companyVo 字段
  - [x] SubTask 2.3: 删除 customerId、customerVo 字段
  - [x] SubTask 2.4: 删除 productName、productNameEn 字段
  - [x] SubTask 2.5: 删除 consigneeType、consigneeCustomerId、consigneeCustomerVo、consigneeFactoryId、consigneeFactoryVo 字段
  - [x] SubTask 2.6: 删除 totalEstimatedQty、totalEstimatedWeight、totalEstimatedVolume 字段
  - [x] SubTask 2.7: 删除 totalActualQty、totalActualWeight、totalActualVolume 字段
  - [x] SubTask 2.8: 更新 Schema 描述

- [x] Task 3: 更新 ShipmentBookingConverter
  - [x] SubTask 3.1: 添加 businessMode 映射
  - [x] SubTask 3.2: 添加 company 转换
  - [x] SubTask 3.3: 删除 customer 转换
  - [x] SubTask 3.4: 删除 consigneeType 相关转换
  - [x] SubTask 3.5: 删除预估/实际汇总字段转换

- [x] Task 4: 更新 ShipmentBookingService
  - [x] SubTask 4.1: 创建时校验 businessMode 和 company 必填
  - [x] SubTask 4.2: 根据 businessMode 自动设置 goodType 默认值
  - [x] SubTask 4.3: 删除收货方自动填充逻辑（不再需要）

## 前端任务

- [x] Task 5: 更新前端 DTO 定义
  - [x] SubTask 5.1: 更新 ShipmentBookingDto.ts 添加 businessMode、companyId、companyVo 字段
  - [x] SubTask 5.2: 删除 customerId、customerVo、productName、productNameEn 等字段
  - [x] SubTask 5.3: 删除 consigneeType 相关字段
  - [x] SubTask 5.4: 删除预估/实际汇总字段

- [x] Task 6: 优化 ShipmentBookingEdit.vue 详情页布局
  - [x] SubTask 6.1: 添加出货类型选择组件
  - [x] SubTask 6.2: 添加出货账户选择组件
  - [x] SubTask 6.3: 出货类型变更时自动设置货物类型
  - [x] SubTask 6.4: 通知方改为多行文本输入
  - [x] SubTask 6.5: 删除主要客户、产品名称、收货方类型、预估/实际汇总字段
  - [x] SubTask 6.6: 按三面板布局重新组织：基本信息、收货方信息、其他信息

- [x] Task 7: 优化 ShipmentBookingMgr.vue 创建界面布局
  - [x] SubTask 7.1: 添加步骤引导
  - [x] SubTask 7.2: 删除冗余字段
  - [x] SubTask 7.3: 优化布局和提示文案

## 验证任务

- [x] Task 8: 后端编译验证
  - [x] SubTask 8.1: 执行 `./mvnw compile` 确保编译通过

- [x] Task 9: 前端类型检查
  - [x] SubTask 9.1: 执行 `npm run typecheck` 确保类型正确

# Task Dependencies

- Task 2 依赖 Task 1
- Task 3 依赖 Task 1, Task 2
- Task 4 依赖 Task 1
- Task 5 依赖 Task 2
- Task 6 依赖 Task 5
- Task 7 依赖 Task 5
- Task 8 依赖 Task 1, Task 2, Task 3, Task 4
- Task 9 依赖 Task 5, Task 6, Task 7
