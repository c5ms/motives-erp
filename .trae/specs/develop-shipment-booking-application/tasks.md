# Tasks

## 后端任务

- [x] Task 1: ShipmentBooking 实体增加收货方类型和收货方字段
  - [x] SubTask 1.1: 在 ShipmentBooking.java 中添加 consigneeType、consigneeCustomer、consigneeFactory 字段（参考 ShipmentOrder 已有实现）
  - [x] SubTask 1.2: 更新 ShipmentBookingDto.java 添加对应字段
  - [x] SubTask 1.3: 更新 ShipmentBookingConverter.java 添加字段映射
  - [x] SubTask 1.4: 执行数据库迁移脚本

- [x] Task 2: ShipmentBookingService 创建时自动填充收货人信息
  - [x] SubTask 2.1: 在 save 方法中，根据 consigneeType 自动填充收货人信息（参考 ShipmentOrderService.save 的实现）
  - [x] SubTask 2.2: 如果 consigneeType 为 CUSTOMER，从 Customer 获取名称和地址填充到 consignee、consigneeEn、consigneeAddress
  - [x] SubTask 2.3: 如果 consigneeType 为 FACTORY，从 Factory 获取名称和地址填充
  - [x] SubTask 2.4: 创建时必须输入收货方类型和收货方

- [x] Task 3: ShipmentBookingService 增强详情查询返回关联出运单
  - [x] SubTask 3.1: 在 getById 方法中查询关联的 ShipmentOrder 列表
  - [x] SubTask 3.2: 为每个 ShipmentOrder 加载货物明细（goods）
  - [x] SubTask 3.3: 更新 ShipmentBookingDto 添加 shipmentOrders 字段
  - [x] SubTask 3.4: 更新 ShipmentBookingConverter 添加出运单转换

- [x] Task 4: ShipmentBookingService 添加出运单匹配校验
  - [x] SubTask 4.1: 在 linkShipmentOrders 方法中添加匹配校验逻辑
  - [x] SubTask 4.2: 校验订舱单客户与出运单买方客户是否一致
  - [x] SubTask 4.3: 校验订舱单货物类型与出运单货物类型是否一致
  - [x] SubTask 4.4: 不匹配时抛出明确的业务异常

- [x] Task 5: ShipmentBookingController 增加查询可用出运单接口
  - [x] SubTask 5.1: 新增 listAvailableShipmentOrders 接口
  - [x] SubTask 5.2: 返回 EFFECTIVE 状态且未关联的出运单
  - [x] SubTask 5.3: 根据订舱单信息过滤匹配的出运单

## 前端任务

- [x] Task 6: 更新前端 DTO 定义
  - [x] SubTask 6.1: 更新 ShipmentBookingDto.ts 添加 shipmentOrders 字段、收货方字段
  - [x] SubTask 6.2: 更新 ShipmentOrderDto.ts（如需）

- [x] Task 7: 重构 ShipmentBookingEdit.vue 为高级模式
  - [x] SubTask 7.1: 添加 HeroHeader 组件展示标题和统计信息
  - [x] SubTask 7.2: 调整页面布局为基本信息面板 + 关联出运单面板 + 费用面板
  - [x] SubTask 7.3: 添加收货方类型和收货方选择（参考 ShipmentOrderEdit.vue）
  - [x] SubTask 7.4: 选择收货方时自动填充收货人信息（仅新建时）
  - [x] SubTask 7.5: 添加关联出运单数统计信息

- [x] Task 8: 创建 ShipmentBookingOrders.vue 关联出运单组件
  - [x] SubTask 8.1: 展示关联的出运单列表（编号、状态、买方、收货方、发票号、货物类型）
  - [x] SubTask 8.2: 实现添加出运单选择器（支持多选，只显示匹配的出运单）
  - [x] SubTask 8.3: 实现移除出运单功能
  - [x] SubTask 8.4: 支持展开查看货物明细

- [x] Task 9: 创建 ShipmentBookingOrderGoods.vue 货物明细组件
  - [x] SubTask 9.1: 展示出运单的货物明细列表
  - [x] SubTask 9.2: 显示供应商、类型、包装单位、预计/实际件数、重量、体积、到仓状态

- [x] Task 10: 更新 ShipmentBookingMgr.vue 列表页
  - [x] SubTask 10.1: 添加"关联出运单数"列
  - [x] SubTask 10.2: 点击数量跳转到详情页

- [x] Task 11: 更新 shipmentBookingApi.ts
  - [x] SubTask 11.1: 添加 getShipmentOrders 接口
  - [x] SubTask 11.2: 添加 listAvailableShipmentOrders 接口
  - [x] SubTask 11.3: 添加 linkShipmentOrders 接口
  - [x] SubTask 11.4: 添加 unlinkShipmentOrders 接口

## 验证任务

- [x] Task 12: 后端单元测试
  - [x] SubTask 12.1: 测试 ShipmentBooking 收货人自动填充
  - [x] SubTask 12.2: 测试 ShipmentBooking 详情查询返回出运单
  - [x] SubTask 12.3: 测试出运单匹配校验逻辑

- [x] Task 13: 前端类型检查
  - [x] SubTask 13.1: 执行 `npm run typecheck` 确保类型正确

- [x] Task 14: 后端测试
  - [x] SubTask 14.1: 执行 `./mvnw test` 确保测试通过

# Task Dependencies

- Task 2 依赖 Task 1
- Task 3 依赖 Task 1
- Task 4 依赖 Task 3
- Task 5 依赖 Task 4
- Task 7 依赖 Task 6
- Task 8 依赖 Task 6, Task 7
- Task 9 依赖 Task 8
- Task 10 依赖 Task 6
- Task 11 依赖 Task 6
- Task 12 依赖 Task 1, Task 2, Task 3, Task 4
- Task 13 依赖 Task 6, Task 7, Task 8, Task 9, Task 10, Task 11
- Task 14 依赖 Task 1, Task 2, Task 3, Task 4, Task 5
