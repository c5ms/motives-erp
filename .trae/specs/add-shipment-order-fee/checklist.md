# Checklist

- [x] ShipmentFee 实体创建完成，包含所有必要字段
- [x] ShipmentFeeRepository 创建完成，支持 findByShipmentOrderId 查询
- [x] ShipmentFeeDto 创建完成，包含所有必要字段
- [x] ShipmentFeeConverter 创建完成，支持 toDto、toDtoList 转换
- [x] ShipmentOrderService.findFees 可查询出货单费用列表
- [x] ShipmentOrderService.saveFees 可保存出货单费用列表
- [x] 费用编辑权限校验：DRAFT/SHIPPED 禁止编辑，PENDING_BOOKING/BOOKED 可编辑
- [x] ShipmentOrderController 暴露 findFees、saveFees 接口
- [x] 前端 ShipmentFeeDto.ts 创建完成
- [x] 前端 shipmentOrderApi 包含 findFees、saveFees 方法
- [x] ShipmentOrderFees.vue 组件实现表格行编辑模式
- [x] ShipmentOrderFees.vue 支持新增、编辑、删除、保存操作
- [x] ShipmentOrderEdit.vue 集成 ShipmentOrderFees 组件
- [x] 费用组件根据出货单状态控制编辑权限
- [x] 后端编译测试通过
- [x] 前端类型检查通过
