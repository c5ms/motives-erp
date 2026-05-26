# Checklist

## 后端检查

- [x] ShipmentBooking.java 新增 consigneeType、consigneeCustomer、consigneeFactory 字段
- [x] ShipmentBookingDto.java 新增对应字段
- [x] ShipmentBookingConverter.java 字段映射正确
- [x] ShipmentBookingService.save() 创建时自动填充收货人信息
- [x] ShipmentBookingService.save() 创建时必须输入收货方类型和收货方
- [x] ShipmentBookingDto.java 新增 shipmentOrders 字段
- [x] ShipmentBookingService.getById() 返回关联出运单及货物明细
- [x] ShipmentBookingService.linkShipmentOrders() 包含匹配校验逻辑
- [x] ShipmentBookingController 新增 listAvailableShipmentOrders 接口
- [x] 所有新增代码遵循核心原则（禁止硬编码、公式锚点、规则锚点等）
- [x] 所有方法有清晰的注释和步骤标记

## 前端检查

- [x] ShipmentBookingDto.ts 新增 shipmentOrders 字段
- [x] ShipmentBookingDto.ts 新增收货方类型和收货方字段
- [x] ShipmentBookingEdit.vue 使用 HeroHeader 组件
- [x] ShipmentBookingEdit.vue 页面布局符合高级模式结构
- [x] ShipmentBookingEdit.vue 收货方选择功能正常
- [x] ShipmentBookingEdit.vue 选择收货方时自动填充收货人信息
- [x] ShipmentBookingOrders.vue 正确展示关联出运单列表
- [x] ShipmentBookingOrders.vue 添加出运单选择器支持多选
- [x] ShipmentBookingOrders.vue 选择器只显示匹配的出运单
- [x] ShipmentBookingOrders.vue 移除出运单功能正常
- [x] ShipmentBookingOrders.vue 支持展开查看货物明细
- [x] ShipmentBookingOrderGoods.vue 正确展示货物明细
- [x] ShipmentBookingMgr.vue 新增"关联出运单数"列
- [x] shipmentBookingApi.ts 新增所有必要接口
- [x] 所有组件 Props 定义正确（数据Props/事件Props/配置Props）

## 功能验证

- [x] 创建订舱单时，必须选择收货方类型和收货方
- [x] 创建订舱单时，选择收货方后自动填充收货人信息
- [x] 订舱单详情页可手动修改收货人信息
- [x] 订舱单详情页正确展示关联出运单列表
- [x] 订舱单详情页可添加出运单（仅显示匹配的出运单）
- [x] 订舱单详情页可移除出运单
- [x] 订舱单详情页可展开查看货物明细
- [x] 订舱单列表页显示关联出运单数量
- [x] 添加不匹配的出运单时显示错误提示

## 测试验证

- [x] `./mvnw test` 执行通过
- [x] `npm run typecheck` 执行通过
