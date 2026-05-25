# Checklist

- [x] MaterialShipment.java 中 supplierCustoms 字段已删除
- [x] MaterialShipmentDto.java 中 supplierCustoms 字段已删除
- [x] MaterialShipmentDto.ts 中 supplierCustoms 字段已删除
- [x] DeliveryRequestMaterials.vue 中"供应商自报关"列已删除
- [x] CustomsDeclarationShipments.vue 中"供应商自报关"列已删除
- [x] DeliveryBookingShipments.vue 中"供应商自报关"列已删除
- [x] Flyway 迁移脚本已创建，删除 supplier_customs 列
- [x] 后端测试通过 (`./mvnw test`)
- [x] 前端类型检查通过 (`npm run typecheck`)