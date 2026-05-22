# Checklist

## 后端检查项

- [x] ExportOrder 实体添加 ShipmentOrder 关联字段（@ManyToOne）
- [x] ExportOrder 实体数据库列映射正确（shipment_order_id）
- [x] ExportOrderDto 添加 shipmentOrderId 字段
- [x] ExportOrderDto 添加 shipmentOrderVo 字段（嵌套对象）
- [x] ShipmentOrderVo 定义正确（id、no、loadingNo、customerShortName）
- [x] ExportOrderConverter 补平 shipmentOrderId 字段正确
- [x] ExportOrderConverter 构建 shipmentOrderVo 对象正确
- [x] ExportOrderService save() 方法处理出货单关联正确
- [x] ExportOrderService validateRequiredFieldsBeforeSubmit() 方法添加出货单必填校验
- [x] 数据库迁移脚本添加 shipment_order_id 列正确
- [x] 数据库迁移脚本添加外键约束正确
- [x] 后端测试通过（`./mvnw test`）

## 前端检查项

- [x] ExportOrderDto.ts 添加 shipmentOrderId 字段
- [x] ExportOrderDto.ts 添加 shipmentOrder 字段
- [x] ExportOrderEdit.vue 添加出货单选择器
- [x] 前端类型检查通过（`npm run typecheck`）

## 代码规范检查项

- [x] 后端代码遵循分层规范
- [x] 后端代码使用锚点注释（公式、规则）
- [x] 后端代码字段注释正确（来源、用途）
- [x] 前端代码遵循组件层级规范
- [x] 外键字段成对出现（xxxId + xxxVo）

## 功能检查项

- [x] 用户编辑出口单时可以选择出货单
- [x] 用户提交出口单时校验必须关联出货单
- [x] 出口单详情页显示关联的出货单信息
- [x] 数据库外键约束生效
