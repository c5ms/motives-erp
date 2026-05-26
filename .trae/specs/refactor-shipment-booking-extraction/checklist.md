# 检查清单

## 领域层检查

- [x] ShipmentBooking 实体创建正确
  - [x] 实体类存在且字段完整
  - [x] ShipmentBookingStatus 枚举正确（DRAFT/SUBMITTED/BOOKING/BOOKED）
  - [x] 物流字段完整（portOfLoading、portOfDestination、consignee等）
  - [x] 费用字段完整（fees、feeAllocationMethod）
  - [x] 汇总字段完整（totalEstimatedQty/Weight/Volume等）

- [x] ShipmentOrder 实体简化正确
  - [x] booking 关联字段存在
  - [x] ShipmentOrderStatus 简化为 DRAFT/EFFECTIVE/SHIPPED
  - [x] 物流字段已移除或标记迁移
  - [x] fees 字段已移除

- [x] ShipmentFee 实体修改正确
  - [x] booking 关联字段存在
  - [x] shipmentOrder 字段保留（兼容过渡期）

## 应用层检查

- [x] ShipmentBookingService 实现正确
  - [x] CRUD 方法存在
  - [x] 状态流转方法存在（submit、accept、complete）
  - [x] 关联 ShipmentOrder 方法存在
  - [x] 费用管理方法存在

- [x] ShipmentBookingActionChecker 实现正确
  - [x] 操作权限定义完整
  - [x] 状态流转权限检查正确

- [x] ShipmentBookingConverter 实现正确
  - [x] toDto 方法正确
  - [x] toEntity 方法正确
  - [x] 汇总逻辑正确

- [x] ShipmentBookingController 实现正确
  - [x] CRUD 接口存在
  - [x] 状态流转接口存在
  - [x] 关联 ShipmentOrder 接口存在

- [x] ShipmentOrderService 简化正确
  - [x] markBooked/markShipped 方法已移除
  - [x] effect 方法存在
  - [x] ship 方法存在
  - [x] 物流相关逻辑已移除

- [x] ShipmentOrderActionChecker 简化正确
  - [x] BOOKING/BOOKED 相关权限已移除
  - [x] EFFECTIVE 状态权限存在

- [x] ShipmentOrderConverter 修改正确
  - [x] 物流字段映射已移除
  - [x] booking 映射存在

- [x] ShipmentFeeConverter 修改正确
  - [x] bookingId 映射存在
  - [x] shipmentOrderId 映射保留

- [x] ShipmentFeeRepository 修改正确
  - [x] findByBookingId 方法存在
  - [x] findByShipmentOrderId 方法保留

- [x] ShipmentFeeAllocator 修改正确
  - [x] 分摊从 ExportOrder 执行
  - [x] 使用 ExportOrder.feeAllocationMethod

- [x] ExportOrderService 修改正确
  - [x] 创建时检查 ShipmentOrder 状态为 EFFECTIVE
  - [x] 物流信息从 booking 获取

- [x] ExportOrderConverter 修改正确
  - [x] 物流字段从 booking 获取

- [x] LogisticsSettlementService 修改正确
  - [x] fee.getBooking() 替换 fee.getShipmentOrder()

## 前端检查

- [x] ShipmentBookingDto.ts 创建正确
  - [x] 字段定义完整
  - [x] 类型正确

- [x] ShipmentBookingApi.ts 创建正确
  - [x] CRUD 方法存在
  - [x] 状态流转方法存在

- [x] ShipmentBookingMgr.vue 创建正确
  - [x] 列表页显示正确
  - [x] 筛选条件正确
  - [x] 状态流转按钮正确

- [x] ShipmentBookingEdit.vue 创建正确
  - [x] 编辑页显示正确
  - [x] 关联 ShipmentOrder 选择器存在
  - [x] 费用管理组件存在

- [x] ShipmentOrderDto.ts 修改正确
  - [x] 物流字段已移除
  - [x] bookingId/bookingVo 字段存在

- [x] ShipmentOrderEdit.vue 修改正确
  - [x] 物流字段输入框已移除
  - [x] 关联订舱单显示存在
  - [x] 状态流转按钮调整正确

- [x] ShipmentOrderMgr.vue 修改正确
  - [x] 物流状态列已移除
  - [x] 关联订舱单列存在

- [x] ExportOrderEdit.vue 修改正确
  - [x] 物流信息从 booking 获取显示

## 数据库迁移检查

- [x] 迁移脚本正确
  - [x] shipment_booking 表创建正确
  - [x] shipment_order 表 booking_id 字段添加正确
  - [x] shipment_fee 表 booking_id 字段添加正确
  - [x] shipment_fee_allocation 表 booking_id 字段添加正确
  - [x] 历史数据迁移逻辑正确

## 测试检查

- [x] 后端单元测试通过
  - [x] ShipmentBookingService 测试通过
  - [x] ShipmentOrderService 测试通过
  - [x] ShipmentFeeAllocator 测试通过

- [x] 集成测试通过
  - [x] 完整业务流程测试通过
  - [x] 多出运单合并订舱测试通过

- [x] 编译测试通过
  - [x] 后端 ./mvnw test 通过
  - [x] 前端 npm run typecheck 通过

## 业务流程检查

- [x] 创建出运单流程正确
  - [x] 可以创建出运单（只填业务信息）
  - [x] 状态为 DRAFT

- [x] 提交生效流程正确
  - [x] DRAFT → EFFECTIVE
  - [x] 可以被关联到 ShipmentBooking

- [x] 创建订舱单流程正确
  - [x] 可以创建订舱单
  - [x] 可以选择多个 EFFECTIVE 状态的 ShipmentOrder
  - [x] 汇总信息正确

- [x] 订舱单状态流转正确
  - [x] DRAFT → SUBMITTED → BOOKING → BOOKED
  - [x] 各状态权限正确

- [x] 创建出口单流程正确
  - [x] 只有 EFFECTIVE 状态的 ShipmentOrder 可以创建出口单
  - [x] 物流信息从 booking 获取

- [x] 费用分摊流程正确
  - [x] 分摊在 ExportOrder 上执行
  - [x] 使用 ExportOrder.feeAllocationMethod

- [x] 出运完成流程正确
  - [x] EFFECTIVE → SHIPPED
  - [x] 相关状态同步正确