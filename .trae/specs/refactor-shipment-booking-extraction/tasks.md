# 任务列表

## 阶段一：领域层实体修改

- [x] Task 1: 创建 ShipmentBooking 实体
  - [x] SubTask 1.1: 创建 ShipmentBooking.java 实体类
  - [x] SubTask 1.2: 创建 ShipmentBookingStatus 枚举（DRAFT/SUBMITTED/BOOKING/BOOKED）
  - [x] SubTask 1.3: 添加物流相关字段（portOfLoading、portOfDestination、consignee等）
  - [x] SubTask 1.4: 添加费用相关字段（fees、feeAllocationMethod）
  - [x] SubTask 1.5: 添加汇总字段（totalEstimatedQty/Weight/Volume等）

- [x] Task 2: 修改 ShipmentOrder 实体
  - [x] SubTask 2.1: 新增 booking 关联字段（@ManyToOne）
  - [x] SubTask 2.2: 简化 ShipmentOrderStatus（移除 BOOKING/BOOKED，保留 DRAFT/EFFECTIVE/SHIPPED）
  - [x] SubTask 2.3: 移除物流字段（标记为待迁移）
  - [x] SubTask 2.4: 移除 fees 字段

- [x] Task 3: 修改 ShipmentFee 实体
  - [x] SubTask 3.1: 新增 booking 关联字段
  - [x] SubTask 3.2: 保留 shipmentOrder 关联字段（兼容过渡期）
  - [x] SubTask 3.3: 添加 @Deprecated 注解到 shipmentOrder 字段

- [x] Task 4: 创建 ShipmentBooking 相关 Model
  - [x] SubTask 4.1: 创建 ShipmentBookingDto.java
  - [x] SubTask 4.2: 创建 ShipmentBookingVo.java
  - [x] SubTask 4.3: 创建 ShipmentBookingQuery.java
  - [x] SubTask 4.4: 创建 ShipmentBookingCommand.java

## 阶段二：应用层服务修改

- [x] Task 5: 创建 ShipmentBookingService
  - [x] SubTask 5.1: 实现 CRUD 基础方法
  - [x] SubTask 5.2: 实现状态流转方法（submit、accept、complete）
  - [x] SubTask 5.3: 实现关联 ShipmentOrder 方法
  - [x] SubTask 5.4: 实现费用管理方法

- [x] Task 6: 创建 ShipmentBookingActionChecker
  - [x] SubTask 6.1: 定义订舱单操作权限
  - [x] SubTask 6.2: 实现状态流转权限检查

- [x] Task 7: 创建 ShipmentBookingConverter
  - [x] SubTask 7.1: 实现 toDto 方法
  - [x] SubTask 7.2: 实现 toEntity 方法
  - [x] SubTask 7.3: 实现汇总逻辑（从 ShipmentOrder 汇总信息）

- [x] Task 8: 创建 ShipmentBookingController
  - [x] SubTask 8.1: 实现 CRUD 接口
  - [x] SubTask 8.2: 实现状态流转接口
  - [x] SubTask 8.3: 实现关联 ShipmentOrder 接口

- [x] Task 9: 修改 ShipmentOrderService
  - [x] SubTask 9.1: 简化状态流转（移除 markBooked/markShipped）
  - [x] SubTask 9.2: 新增 effect 方法（DRAFT → EFFECTIVE）
  - [x] SubTask 9.3: 新增 ship 方法（EFFECTIVE → SHIPPED）
  - [x] SubTask 9.4: 移除物流相关业务逻辑

- [x] Task 10: 修改 ShipmentOrderActionChecker
  - [x] SubTask 10.1: 移除 BOOKING/BOOKED 相关权限检查
  - [x] SubTask 10.2: 新增 EFFECTIVE 状态相关权限

- [x] Task 11: 修改 ShipmentOrderConverter
  - [x] SubTask 11.1: 移除物流字段映射
  - [x] SubTask 11.2: 添加 booking 映射
  - [x] SubTask 11.3: 更新 ShipmentOrderDto

- [x] Task 12: 修改 ShipmentFeeConverter
  - [x] SubTask 12.1: 添加 bookingId 映射
  - [x] SubTask 12.2: 保留 shipmentOrderId 映射（兼容过渡期）

- [x] Task 13: 修改 ShipmentFeeRepository
  - [x] SubTask 13.1: 新增 findByBookingId 方法
  - [x] SubTask 13.2: 保留 findByShipmentOrderId 方法（兼容过渡期）

- [x] Task 14: 修改 ShipmentFeeAllocator
  - [x] SubTask 14.1: 分摊改为从 ExportOrder 执行
  - [x] SubTask 14.2: 使用 ExportOrder.feeAllocationMethod
  - [x] SubTask 14.3: 更新分摊逻辑

- [x] Task 15: 修改 ExportOrderService
  - [x] SubTask 15.1: 创建时检查 ShipmentOrder 状态为 EFFECTIVE
  - [x] SubTask 15.2: 物流信息改为从 booking 获取

- [x] Task 16: 修改 ExportOrderConverter
  - [x] SubTask 16.1: 物流字段改为从 booking 获取（通过 shipmentOrder.booking）

- [x] Task 17: 修改 LogisticsSettlementService
  - [x] SubTask 17.1: fee.getShipmentOrder() → fee.getBooking()

## 阶段三：前端修改

- [x] Task 18: 创建前端 ShipmentBooking 相关文件
  - [x] SubTask 18.1: 创建 ShipmentBookingDto.ts
  - [x] SubTask 18.2: 创建 ShipmentBookingVo.ts
  - [x] SubTask 18.3: 创建 ShipmentBookingQuery.ts
  - [x] SubTask 18.4: 创建 ShipmentBookingApi.ts

- [x] Task 19: 创建 ShipmentBookingMgr.vue
  - [x] SubTask 19.1: 实现订舱单列表页
  - [x] SubTask 19.2: 实现筛选条件
  - [x] SubTask 19.3: 实现状态流转按钮

- [x] Task 20: 创建 ShipmentBookingEdit.vue
  - [x] SubTask 20.1: 实现订舱单编辑页
  - [x] SubTask 20.2: 实现关联 ShipmentOrder 选择器
  - [x] SubTask 20.3: 实现费用管理组件

- [x] Task 21: 修改 ShipmentOrderDto.ts
  - [x] SubTask 21.1: 移除物流字段
  - [x] SubTask 21.2: 新增 bookingId/bookingVo 字段

- [x] Task 22: 修改 ShipmentOrderEdit.vue
  - [x] SubTask 22.1: 移除物流字段输入框
  - [x] SubTask 22.2: 新增关联订舱单显示
  - [x] SubTask 22.3: 调整状态流转按钮

- [x] Task 23: 修改 ShipmentOrderMgr.vue
  - [x] SubTask 23.1: 移除物流状态列
  - [x] SubTask 23.2: 新增关联订舱单列

- [x] Task 24: 修改 ExportOrderEdit.vue
  - [x] SubTask 24.1: 物流信息改为从 booking 获取显示

## 阶段四：数据库迁移

- [x] Task 25: 创建数据库迁移脚本
  - [x] SubTask 25.1: 创建 shipment_booking 表
  - [x] SubTask 25.2: shipment_order 表新增 booking_id 字段
  - [x] SubTask 25.3: shipment_fee 表新增 booking_id 字段
  - [x] SubTask 25.4: shipment_fee_allocation 表新增 booking_id 字段
  - [x] SubTask 25.5: 数据迁移脚本（历史数据迁移）

## 阶段五：测试验证

- [x] Task 26: 后端单元测试
  - [x] SubTask 26.1: ShipmentBookingService 测试
  - [x] SubTask 26.2: ShipmentOrderService 简化后测试
  - [x] SubTask 26.3: ShipmentFeeAllocator 测试

- [x] Task 27: 集成测试
  - [x] SubTask 27.1: 完整业务流程测试
  - [x] SubTask 27.2: 多出运单合并订舱测试

- [x] Task 28: 编译验证
  - [x] SubTask 28.1: 后端 ./mvnw test 通过
  - [x] SubTask 28.2: 前端 npm run typecheck 通过

# 任务依赖关系

- Task 5-8 依赖 Task 1-4（Service 需要 Entity 和 Model）
- Task 9-17 依赖 Task 1-4（修改现有服务需要新实体）
- Task 18-24 依赖 Task 5-17（前端需要后端 API）
- Task 25 依赖 Task 1-24（数据库迁移在代码修改后执行）
- Task 26-28 依赖 Task 1-25（测试需要所有功能完成）

# 并行任务

以下任务可以并行执行：
- Task 1-4（领域层修改可并行）
- Task 5-8 和 Task 9-17（新增服务和修改服务可并行）
- Task 18-20 和 Task 21-24（新增前端页面和修改现有页面可并行）
- Task 26 和 Task 27（测试任务可并行）