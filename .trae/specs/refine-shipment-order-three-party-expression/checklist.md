# Checklist

## 领域层检查

- [x] BuyerType 枚举创建正确
  - [x] 枚举值完整（CUSTOMER/COMPANY/FACTORY）
  - [x] 注释说明清晰

- [x] ConsigneeType 枚举创建正确
  - [x] 枚举值完整（CUSTOMER/FACTORY）
  - [x] 注释说明清晰

- [x] ShipmentOrder 实体修改正确
  - [x] company 字段存在（卖方/出货账户）
  - [x] buyerType 字段存在
  - [x] buyerCustomer/buyerCompany/buyerFactory 字段存在
  - [x] consigneeType 字段存在
  - [x] consigneeCustomer/consigneeFactory 字段存在
  - [x] customer 和 receiveFactory 字段已移除
  - [x] validateBuyer() 校验方法存在
  - [x] validateConsignee() 校验方法存在
  - [x] 禁止卖方=买方校验存在

## 应用层 Model 检查

- [x] ShipmentOrderDto 修改正确
  - [x] 新字段定义完整
  - [x] 旧字段已移除
  - [x] Swagger 注解完整

- [x] ShipmentOrderQuery 修改正确
  - [x] buyerType 查询条件存在
  - [x] consigneeType 查询条件存在
  - [x] customerId 查询条件已移除

- [x] ShipmentOrderConverter 修改正确
  - [x] 新字段映射正确
  - [x] 旧字段映射已移除

- [x] ShipmentOrderActionChecker 修改正确
  - [x] 状态权限检查正确（DRAFT/EFFECTIVE/SHIPPED）

## 应用层 Service 检查

- [x] ShipmentOrderService 修改正确
  - [x] save() 新字段处理正确
  - [x] 条件必填校验调用正确
  - [x] 旧字段逻辑已移除

- [x] ExportOrderService 修改正确
  - [x] 创建时校验 ShipmentOrder.status=EFFECTIVE
  - [x] 物流信息从 booking 获取

- [x] ExportOrderConverter 修改正确
  - [x] 物流字段从 booking 获取

- [x] LogisticsSettlementService 修改正确
  - [x] fee.getBooking() 替换正确

## 前端检查

- [x] ShipmentOrderDto.ts 修改正确
  - [x] 新字段定义完整
  - [x] 旧字段已移除

- [x] ShipmentOrderEdit.vue 修改正确
  - [x] 卖方选择器存在
  - [x] 买方类型选择器及条件字段存在
  - [x] 收货方类型选择器及条件字段存在
  - [x] 旧字段输入框已移除

- [x] ShipmentOrderMgr.vue 修改正确
  - [x] 列表显示买方/收货方信息
  - [x] 筛选条件包含类型选择

## 数据库迁移检查

- [x] 迁移脚本正确
  - [x] shipment_order 表新字段添加正确
  - [x] shipment_order 表旧字段移除正确
  - [x] 历史数据迁移逻辑正确

## 编译验证检查

- [x] 后端编译通过
  - [x] ./mvnw compile 无错误

- [x] 前端类型检查通过
  - [x] npm run typecheck 无错误

## 业务流程检查

- [x] 创建出运单流程正确
  - [x] 可以选择卖方（Company）
  - [x] 可以选择买方类型及对应买方
  - [x] 可以选择收货方类型及对应收货方
  - [x] 条件必填校验生效

- [x] 生效流程正确
  - [x] DRAFT → EFFECTIVE 状态流转正确

- [x] 出运完成流程正确
  - [x] EFFECTIVE → SHIPPED 状态流转正确

- [x] 创建出口单流程正确
  - [x] 只有 EFFECTIVE 状态的 ShipmentOrder 可以创建出口单