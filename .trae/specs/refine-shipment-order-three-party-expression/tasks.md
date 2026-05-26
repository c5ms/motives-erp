# Tasks

## 阶段一：领域层枚举与实体修改

- [x] Task 1: 创建 BuyerType 枚举
  - [x] SubTask 1.1: 创建 BuyerType.java（CUSTOMER/COMPANY/FACTORY）
  - [x] SubTask 1.2: 添加枚举说明注释

- [x] Task 2: 创建 ConsigneeType 枚举
  - [x] SubTask 2.1: 创建 ConsigneeType.java（CUSTOMER/FACTORY）
  - [x] SubTask 2.2: 添加枚举说明注释

- [x] Task 3: 修改 ShipmentOrder 实体
  - [x] SubTask 3.1: 新增 company 字段（卖方/出货账户）
  - [x] SubTask 3.2: 新增 buyerType 字段
  - [x] SubTask 3.3: 新增 buyerCustomer/buyerCompany/buyerFactory 字段
  - [x] SubTask 3.4: 新增 consigneeType 字段
  - [x] SubTask 3.5: 新增 consigneeCustomer/consigneeFactory 字段
  - [x] SubTask 3.6: 移除 customer 和 receiveFactory 字段
  - [x] SubTask 3.7: 添加条件必填校验方法 validateBuyer() 和 validateConsignee()
  - [x] SubTask 3.8: 添加禁止卖方=买方校验（buyerType=COMPANY 时）

## 阶段二：应用层 Model 修改

- [x] Task 4: 修改 ShipmentOrderDto
  - [x] SubTask 4.1: 新增买方/收货方相关字段
  - [x] SubTask 4.2: 移除 customer/receiveFactory 相关字段
  - [x] SubTask 4.3: 添加 Swagger 注解

- [x] Task 5: 修改 ShipmentOrderQuery
  - [x] SubTask 5.1: 新增 buyerType 查询条件
  - [x] SubTask 5.2: 新增 consigneeType 查询条件
  - [x] SubTask 5.3: 移除 customerId 查询条件

- [x] Task 6: 修改 ShipmentOrderConverter
  - [x] SubTask 6.1: 新增买方/收货方字段映射
  - [x] SubTask 6.2: 移除旧字段映射

- [x] Task 7: 修改 ShipmentOrderActionChecker
  - [x] SubTask 7.1: 确认状态权限检查（DRAFT/EFFECTIVE/SHIPPED）

## 阶段三：应用层 Service 修改

- [x] Task 8: 修改 ShipmentOrderService
  - [x] SubTask 8.1: save() 新增买方/收货方字段处理
  - [x] SubTask 8.2: 添加条件必填校验调用
  - [x] SubTask 8.3: 移除旧字段相关逻辑

- [x] Task 9: 修改 ExportOrderService
  - [x] SubTask 9.1: 创建出口单时校验 ShipmentOrder.status=EFFECTIVE
  - [x] SubTask 9.2: 物流字段改为从 booking 获取

- [x] Task 10: 修改 ExportOrderConverter
  - [x] SubTask 10.1: 物流字段改为从 booking 获取

- [x] Task 11: 修改 LogisticsSettlementService
  - [x] SubTask 11.1: fee.getShipmentOrder() → fee.getBooking()

## 阶段四：前端修改

- [ ] Task 12: 修改 ShipmentOrderDto.ts
  - [ ] SubTask 12.1: 新增买方/收货方相关字段
  - [ ] SubTask 12.2: 移除 customer/receiveFactory 相关字段

- [ ] Task 13: 修改 ShipmentOrderEdit.vue
  - [ ] SubTask 13.1: 新增卖方（Company）选择器
  - [ ] SubTask 13.2: 新增买方类型选择器及条件字段
  - [ ] SubTask 13.3: 新增收货方类型选择器及条件字段
  - [ ] SubTask 13.4: 移除旧字段输入框

- [ ] Task 14: 修改 ShipmentOrderMgr.vue
  - [ ] SubTask 14.1: 列表显示买方/收货方信息
  - [ ] SubTask 14.2: 筛选条件新增类型选择

## 阶段五：数据库迁移

- [ ] Task 15: 创建数据库迁移脚本
  - [ ] SubTask 15.1: shipment_order 表新增字段（company_id、buyer_type、buyer_customer_id、buyer_company_id、buyer_factory_id、consignee_type、consignee_customer_id、consignee_factory_id）
  - [ ] SubTask 15.2: shipment_order 表移除字段（customer_id、receive_factory_id）
  - [ ] SubTask 15.3: 历史数据迁移脚本

## 阶段六：验证

- [ ] Task 16: 编译验证
  - [ ] SubTask 16.1: 后端 ./mvnw compile 通过
  - [ ] SubTask 16.2: 前端 npm run typecheck 通过

# Task Dependencies

- Task 3 依赖 Task 1, Task 2（实体修改需要枚举）
- Task 4-7 依赖 Task 3（Model 修改需要实体）
- Task 8 依赖 Task 3, Task 4-7（Service 修改需要 Model）
- Task 9-11 依赖 Task 8（关联服务修改）
- Task 12-14 依赖 Task 4-7（前端修改需要 DTO）
- Task 15 依赖 Task 1-14（数据库迁移在代码修改后执行）
- Task 16 依赖 Task 1-15（验证需要所有功能完成）

# 并行任务

以下任务可以并行执行：
- Task 1 和 Task 2（枚举创建可并行）
- Task 4-7（Model 修改可并行）
- Task 9-11（关联服务修改可并行）
- Task 12-14（前端修改可并行）