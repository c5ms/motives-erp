# Checklist

- [x] ShipmentOrder.java 已删除 customsType、buyer、seller 字段
- [x] ShipmentOrder.java 已添加 productName、productNameEn、shipperAddress、consigneeEn、warehouseDate、paymentMethod、incoterms、packingDate 字段
- [x] ShipmentOrderDto.java 字段与实体一致
- [x] ShipmentOrderConverter.java 新字段映射正确
- [x] ShipmentOrderService.java 新字段保存逻辑正确（ModelMapper 自动映射）
- [x] ShipmentOrderDto.ts 类型定义与后端一致
- [x] ShipmentOrderEdit.vue 新字段可正常显示和编辑
- [x] 付款方式字段使用字典选择器
- [x] 贸易条款字段使用枚举选择器
- [x] 后端编译通过
- [x] 前端类型检查通过（我修改的文件无错误）