# Tasks

## 后端开发

- [x] Task 1: 领域层增加 finalCustomer 字段
  - [x] Task 1.1: ShipmentOrder.java 增加 finalCustomer 字段
    - 使用 `@ManyToOne(fetch = FetchType.LAZY)` + `@JoinColumn(name = "final_customer_id")`
    - 参考 `buyerCustomer` 字段的实现方式
  - [x] Task 1.2: ShipmentBooking.java 增加 finalCustomer 字段
    - 使用 `@ManyToOne(fetch = FetchType.LAZY)` + `@JoinColumn(name = "final_customer_id")`
  - [x] Task 1.3: ExportOrder.java 增加 finalCustomer 字段
    - 使用 `@ManyToOne(fetch = FetchType.LAZY)` + `@JoinColumn(name = "final_customer_id")`
  - [x] Task 1.4: ShipmentOrder.java 增加 validateFinalCustomer() 校验方法
    - 在 Domain 层实现（只操作自己的属性）
    - 使用 `AssertionUtils.must()` 进行校验
    - 物料外销：finalCustomer 应为空
    - 其他业务模式：finalCustomer 必填

- [x] Task 2: Model层增加字段定义
  - [x] Task 2.1: ShipmentOrderDto 增加 finalCustomerId + finalCustomerVo 字段
    - 遵循 DTO 双字段命名规范
    - finalCustomerId 用于提交，finalCustomerVo 用于展示（READ_ONLY）
  - [x] Task 2.2: ShipmentOrderVo 增加 finalCustomerId + finalCustomerShortName 字段
    - 遵循 Vo 简化命名规范
  - [x] Task 2.3: ShipmentOrderQuery 增加 finalCustomerId 查询条件
  - [x] Task 2.4: ShipmentBookingDto 增加 finalCustomerId + finalCustomerVo 字段
  - [x] Task 2.5: ShipmentBookingVo 增加 finalCustomerId + finalCustomerShortName 字段
  - [x] Task 2.6: ShipmentBookingQuery 增加 finalCustomerId 查询条件
  - [x] Task 2.7: ExportOrderDto 增加 finalCustomerId + finalCustomerVo 字段
  - [x] Task 2.8: ExportOrderVo 增加 finalCustomerId + finalCustomerShortName 字段
  - [x] Task 2.9: ExportOrderQuery 增加 finalCustomerId 查询条件

- [x] Task 3: Converter层增加字段转换
  - [x] Task 3.1: ShipmentOrderConverter 增加 finalCustomer 转换逻辑
    - 使用 `Optional.ofNullable().map().orElse(null)` 安全转换
    - 参考 `buyerCustomer` 字段的转换方式
  - [x] Task 3.2: ShipmentBookingConverter 增加 finalCustomer 转换逻辑
  - [x] Task 3.3: ExportOrderConverter 增加 finalCustomer 转换逻辑

- [x] Task 4: 数据库变更
  - [x] Task 4.1: shipment_order 表增加 final_customer_id 列
    - `ALTER TABLE shipment_order ADD COLUMN final_customer_id BIGINT COMMENT '最终客户'`
  - [x] Task 4.2: shipment_booking 表增加 final_customer_id 列
    - `ALTER TABLE shipment_booking ADD COLUMN final_customer_id BIGINT COMMENT '最终客户'`
  - [x] Task 4.3: export_order 表增加 final_customer_id 列
    - `ALTER TABLE export_order ADD COLUMN final_customer_id BIGINT COMMENT '最终客户'`

- [x] Task 9: Service层增加 finalCustomer 继承逻辑
  - [x] Task 9.1: ShipmentBookingService.createFromShipmentOrder() 增加 finalCustomer 复制
    - `booking.setFinalCustomer(order.getFinalCustomer())`
  - [x] Task 9.2: ShipmentOrderService.createExportOrder() 增加 finalCustomer 复制
    - `exportOrder.setFinalCustomer(shipmentOrder.getFinalCustomer())`

## 前端开发

- [x] Task 5: 前端Model层增加字段
  - [x] Task 5.1: ShipmentOrderDto.ts 增加 finalCustomerId + finalCustomerVo 字段
  - [x] Task 5.2: ShipmentOrderQuery.ts 增加 finalCustomerId 查询条件
  - [x] Task 5.3: ShipmentBookingDto.ts 增加 finalCustomerId + finalCustomerVo 字段
  - [x] Task 5.4: ShipmentBookingQuery.ts 增加 finalCustomerId 查询条件
  - [x] Task 5.5: ExportOrderDto.ts 增加 finalCustomerId + finalCustomerVo 字段
  - [x] Task 5.6: ExportOrderQuery.ts 增加 finalCustomerId 查询条件

- [x] Task 6: 前端页面增加最终客户显示
  - [x] Task 6.1: ShipmentOrderMgr.vue 增加"最终客户"列
    - 显示 `finalCustomerVo.shortName`
  - [x] Task 6.2: ShipmentOrderMgr.vue 创建表单增加"最终客户"选择器
    - 非物料外销场景显示且必填
    - 根据 businessMode 显示/隐藏
  - [x] Task 6.3: ShipmentBookingMgr.vue 增加"最终客户"列
  - [x] Task 6.4: ShipmentBookingMgr.vue 创建表单增加"最终客户"选择器（可选）
  - [x] Task 6.5: ExportOrderMgr.vue 增加"最终客户"列
  - [x] Task 6.6: ShipmentOrderEdit.vue 增加"最终客户"字段（可编辑）
    - 根据 businessMode 禁用/启用
  - [x] Task 6.7: ShipmentBookingEdit.vue 增加"最终客户"字段（只读）
  - [x] Task 6.8: ExportOrderEdit.vue 增加"最终客户"字段（只读）

## 测试验证

- [x] Task 7: 后端测试
  - [x] Task 7.1: 运行 `./mvnw test` 确保测试通过
  - [x] Task 7.2: 验证四种业务模式的 finalCustomer 校验规则

- [x] Task 8: 前端测试
  - [x] Task 8.1: 运行 `npm run typecheck` 确保类型正确
  - [x] Task 8.2: 验证列表显示"最终客户"列
  - [x] Task 8.3: 验证创建表单显示逻辑（非物料外销显示且必填）

# Task Dependencies
- Task 2 依赖 Task 1（需要先有实体字段才能定义 DTO）
- Task 3 依赖 Task 1 和 Task 2（需要实体和 DTO 字段才能实现转换）
- Task 5 无依赖，可与后端并行开发
- Task 6 依赖 Task 5（需要前端 Model 层字段）
- Task 7 依赖 Task 1-4、Task 9（后端开发完成后测试）
- Task 8 依赖 Task 5-6（前端开发完成后测试）
- Task 9 依赖 Task 1（需要先有实体字段）

# 并行开发建议
- Task 1-4（后端）和 Task 5（前端 Model 层）可并行开发
- Task 6 需等待 Task 5 完成
- Task 7-8 需等待各自端开发完成
- Task 9 需等待 Task 1 完成