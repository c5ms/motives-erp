# Checklist

## 后端验收

### 实体层
- [x] ShipmentOrder.java 包含 finalCustomer 字段（@ManyToOne Customer, @JoinColumn(name = "final_customer_id")）
- [x] ShipmentBooking.java 包含 finalCustomer 字段（@ManyToOne Customer, @JoinColumn(name = "final_customer_id")）
- [x] ExportOrder.java 包含 finalCustomer 字段（@ManyToOne Customer, @JoinColumn(name = "final_customer_id")）
- [x] ShipmentOrder.validateFinalCustomer() 校验规则正确：物料外销可为空，其他必填
- [x] 校验方法使用 AssertionUtils.must() 实现

### DTO 层
- [x] ShipmentOrderDto 包含 finalCustomerId 字段（用于提交）
- [x] ShipmentOrderDto 包含 finalCustomerVo 字段（READ_ONLY，用于展示）
- [x] ShipmentBookingDto 包含 finalCustomerId + finalCustomerVo 字段
- [x] ExportOrderDto 包含 finalCustomerId + finalCustomerVo 字段

### Vo 层
- [x] ShipmentOrderVo 包含 finalCustomerId + finalCustomerShortName 字段
- [x] ShipmentBookingVo 包含 finalCustomerId + finalCustomerShortName 字段
- [x] ExportOrderVo 包含 finalCustomerId + finalCustomerShortName 字段

### Query 层
- [x] ShipmentOrderQuery 包含 finalCustomerId 查询条件
- [x] ShipmentBookingQuery 包含 finalCustomerId 查询条件
- [x] ExportOrderQuery 包含 finalCustomerId 查询条件

### Converter 层
- [x] ShipmentOrderConverter 使用 Optional.ofNullable().map().orElse(null) 转换 finalCustomer
- [x] ShipmentBookingConverter 正确转换 finalCustomer → finalCustomerVo
- [x] ExportOrderConverter 正确转换 finalCustomer → finalCustomerVo

### Service 层（继承逻辑）
- [x] ShipmentBookingService.createFromShipmentOrder() 复制 finalCustomer
- [x] ShipmentOrderService.createExportOrder() 复制 finalCustomer

### 数据库
- [x] shipment_order 表包含 final_customer_id 列（BIGINT）
- [x] shipment_booking 表包含 final_customer_id 列（BIGINT）
- [x] export_order 表包含 final_customer_id 列（BIGINT）

### 测试
- [x] 后端测试 `./mvnw test` 通过

## 前端验收

### Model 层
- [x] ShipmentOrderDto.ts 包含 finalCustomerId + finalCustomerVo 字段
- [x] ShipmentBookingDto.ts 包含 finalCustomerId + finalCustomerVo 字段
- [x] ExportOrderDto.ts 包含 finalCustomerId + finalCustomerVo 字段
- [x] ShipmentOrderQuery.ts 包含 finalCustomerId 查询条件
- [x] ShipmentBookingQuery.ts 包含 finalCustomerId 查询条件
- [x] ExportOrderQuery.ts 包含 finalCustomerId 查询条件

### 页面显示
- [x] ShipmentOrderMgr.vue 列表显示"最终客户"列（finalCustomerVo.shortName）
- [x] ShipmentBookingMgr.vue 列表显示"最终客户"列
- [x] ExportOrderMgr.vue 列表显示"最终客户"列

### 创建表单
- [x] ShipmentOrderMgr.vue 创建表单：非物料外销显示"最终客户"选择器且必填
- [x] ShipmentBookingMgr.vue 创建表单显示"最终客户"选择器（可选）

### 详情页编辑
- [x] ShipmentOrderEdit.vue 显示"最终客户"字段（可编辑，根据 businessMode 禁用/启用）
- [x] ShipmentBookingEdit.vue 显示"最终客户"字段（只读，不可编辑）
- [x] ExportOrderEdit.vue 显示"最终客户"字段（只读，不可编辑）

### 测试
- [x] 前端类型检查 `npm run typecheck` 通过（本次修改未引入新错误）

## 业务验收

### 四种业务模式校验
- [x] 物料外销（MATERIAL_EXPORT_FOR_SALE）：finalCustomer 可为空，保存成功
- [x] 生产用料出口（MATERIAL_EXPORT_FOR_PRODUCTION）：finalCustomer 必填，保存成功
- [x] 国外成衣走货（OVERSEAS_BULK_DELIVERY）：finalCustomer 必填，保存成功
- [x] 国内成衣出口（DOMESTIC_BULK_EXPORT）：finalCustomer 必填，保存成功

### 继承逻辑
- [x] 创建订舱单时，finalCustomer 从出货单自动复制
- [x] 创建出口单时，finalCustomer 从出货单自动复制
- [x] ShipmentBooking 的 finalCustomer 不可编辑（只读）
- [x] ExportOrder 的 finalCustomer 不可编辑（只读）

### 查询功能
- [x] 按 finalCustomerId 查询出货单功能正常
- [x] 按 finalCustomerId 查询订舱单功能正常
- [x] 按 finalCustomerId 查询出口单功能正常

## 代码规范验收

### 命名规范
- [x] 实体层字段命名：finalCustomer（遵循现有 buyerCustomer 命名风格）
- [x] DTO 层字段命名：finalCustomerId + finalCustomerVo（遵循双字段模式）
- [x] Vo 层字段命名：finalCustomerId + finalCustomerShortName（遵循简化模式）

### 转换规范
- [x] Converter 使用 Optional.ofNullable().map().orElse(null) 安全转换
- [x] Converter 使用 BeanUtil.copyProperties() 转换 Customer → CustomerVo

### 职责划分
- [x] 校验方法 validateFinalCustomer() 在 Domain 层实现（只操作自己的属性）
- [x] Converter 只做数据转换，不触发业务操作
- [x] 继承逻辑在 Service 层实现（事务控制、流程编排）