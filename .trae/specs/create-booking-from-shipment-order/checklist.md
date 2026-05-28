# Checklist

## 后端检查

- [x] CreateBookingFromShipmentOrderCommand.java 创建完成，包含 remark 字段
- [x] ShipmentOrderService.createBooking() 方法实现正确
- [x] ShipmentOrderService.createBooking() 校验出货单状态为 EFFECTIVE
- [x] ShipmentOrderService.createBooking() 校验出货单未关联订舱单
- [x] ShipmentOrderService.createBooking() 正确创建订舱单并关联出货单
- [x] ShipmentOrderService.createBooking() 根据收货方自动填充收货人信息
- [x] ShipmentOrderController.createBooking() 接口实现正确
- [x] ShipmentOrderAction.java 新增 createBooking 权限字段
- [x] ShipmentOrderActionChecker.java 新增 createBooking 权限判断逻辑
- [x] ShipmentOrderConverter.java 正确转换 createBooking 权限
- [x] 所有新增代码遵循核心原则（禁止硬编码、公式锚点、规则锚点等）
- [x] 所有方法有清晰的注释和步骤标记

## 前端检查

- [x] shipmentOrderApi.ts 新增 createBooking API 方法
- [x] CreateBookingDialog.vue 对话框组件创建完成
- [x] CreateBookingDialog.vue 包含备注输入框（必填）
- [x] CreateBookingDialog.vue 包含确认和取消按钮
- [x] ShipmentOrderEdit.vue 新增"提交订舱委托"按钮
- [x] ShipmentOrderEdit.vue 添加 canCreateBooking 权限判断
- [x] ShipmentOrderEdit.vue 点击按钮显示对话框
- [x] ShipmentOrderEdit.vue 创建成功后刷新页面数据
- [x] 所有组件 Props 定义正确（数据Props/事件Props/配置Props）

## 功能验证

- [x] 出货单状态为 EFFECTIVE 且未关联订舱单时显示"提交订舱委托"按钮
- [x] 点击按钮弹出创建订舱委托对话框
- [x] 对话框中备注输入框为必填
- [x] 确认创建后，订舱单信息正确填充
- [x] 订舱单的出货账户与出货单的卖方一致
- [x] 订舱单的出货线路与出货单的出货线路一致
- [x] 订舱单的货物类型与出货单的货物类型一致
- [x] 订舱单的收货方类型与出货单的收货方类型一致
- [x] 订舱单的收货方与出货单的收货方一致
- [x] 订舱单的收货人根据收货方自动填充正确
- [x] 订舱单的收货人英文根据收货方自动填充正确
- [x] 订舱单的收货人地址根据收货方自动填充正确
- [x] 出货单自动关联到新创建的订舱单
- [x] 创建成功后页面刷新显示关联的订舱单信息

## 测试验证

- [x] `./mvnw test` 执行通过
- [x] `npm run typecheck` 执行通过