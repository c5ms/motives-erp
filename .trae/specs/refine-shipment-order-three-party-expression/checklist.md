# Checklist

## 领域层检查

- [ ] BuyerType 枚举创建正确
  - [ ] 枚举值完整（CUSTOMER/COMPANY/FACTORY）
  - [ ] 注释说明清晰

- [ ] ConsigneeType 枚举创建正确
  - [ ] 枚举值完整（CUSTOMER/FACTORY）
  - [ ] 注释说明清晰

- [ ] ShipmentOrder 实体修改正确
  - [ ] company 字段存在（卖方/出货账户）
  - [ ] buyerType 字段存在
  - [ ] buyerCustomer/buyerCompany/buyerFactory 字段存在
  - [ ] consigneeType 字段存在
  - [ ] consigneeCustomer/consigneeFactory 字段存在
  - [ ] customer 和 receiveFactory 字段已移除
  - [ ] validateBuyer() 校验方法存在
  - [ ] validateConsignee() 校验方法存在
  - [ ] 禁止卖方=买方校验存在

## 应用层 Model 检查

- [ ] ShipmentOrderDto 修改正确
  - [ ] 新字段定义完整
  - [ ] 旧字段已移除
  - [ ] Swagger 注解完整

- [ ] ShipmentOrderQuery 修改正确
  - [ ] buyerType 查询条件存在
  - [ ] consigneeType 查询条件存在
  - [ ] customerId 查询条件已移除

- [ ] ShipmentOrderConverter 修改正确
  - [ ] 新字段映射正确
  - [ ] 旧字段映射已移除

- [ ] ShipmentOrderActionChecker 修改正确
  - [ ] 状态权限检查正确（DRAFT/EFFECTIVE/SHIPPED）

## 应用层 Service 检查

- [ ] ShipmentOrderService 修改正确
  - [ ] save() 新字段处理正确
  - [ ] 条件必填校验调用正确
  - [ ] 旧字段逻辑已移除

- [ ] ExportOrderService 修改正确
  - [ ] 创建时校验 ShipmentOrder.status=EFFECTIVE
  - [ ] 物流信息从 booking 获取

- [ ] ExportOrderConverter 修改正确
  - [ ] 物流字段从 booking 获取

- [ ] LogisticsSettlementService 修改正确
  - [ ] fee.getBooking() 替换正确

## 前端检查

- [ ] ShipmentOrderDto.ts 修改正确
  - [ ] 新字段定义完整
  - [ ] 旧字段已移除

- [ ] ShipmentOrderEdit.vue 修改正确
  - [ ] 卖方选择器存在
  - [ ] 买方类型选择器及条件字段存在
  - [ ] 收货方类型选择器及条件字段存在
  - [ ] 旧字段输入框已移除

- [ ] ShipmentOrderMgr.vue 修改正确
  - [ ] 列表显示买方/收货方信息
  - [ ] 筛选条件包含类型选择

## 数据库迁移检查

- [ ] 迁移脚本正确
  - [ ] shipment_order 表新字段添加正确
  - [ ] shipment_order 表旧字段移除正确
  - [ ] 历史数据迁移逻辑正确

## 编译验证检查

- [ ] 后端编译通过
  - [ ] ./mvnw compile 无错误

- [ ] 前端类型检查通过
  - [ ] npm run typecheck 无错误

## 业务流程检查

- [ ] 创建出运单流程正确
  - [ ] 可以选择卖方（Company）
  - [ ] 可以选择买方类型及对应买方
  - [ ] 可以选择收货方类型及对应收货方
  - [ ] 条件必填校验生效

- [ ] 生效流程正确
  - [ ] DRAFT → EFFECTIVE 状态流转正确

- [ ] 出运完成流程正确
  - [ ] EFFECTIVE → SHIPPED 状态流转正确

- [ ] 创建出口单流程正确
  - [ ] 只有 EFFECTIVE 状态的 ShipmentOrder 可以创建出口单