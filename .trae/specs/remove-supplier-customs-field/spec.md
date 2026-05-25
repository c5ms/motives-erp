# 删除 MaterialShipment.supplierCustoms 属性 Spec

## Why
`supplierCustoms`（供应商自报关）属性业务语义不清晰，实际业务逻辑为：只要报关状态不是"不需要"(NA)，则需要报关。该属性冗余，应删除。

## What Changes
- **BREAKING**: 删除 `MaterialShipment.supplierCustoms` 属性（后端实体、DTO）
- 删除前端所有使用该属性的展示列和编辑控件
- 删除数据库字段 `supplier_customs`

## Impact
- Affected code:
  - 后端: `MaterialShipment.java`, `MaterialShipmentDto.java`
  - 前端: `DeliveryRequestMaterials.vue`, `CustomsDeclarationShipments.vue`, `DeliveryBookingShipments.vue`, `MaterialShipmentDto.ts`
- 数据库: `material_shipment` 表的 `supplier_customs` 列

## REMOVED Requirements
### Requirement: 供应商自报关属性
**Reason**: 业务逻辑简化，报关需求由报关状态决定，而非单独字段标记
**Migration**: 删除数据库字段，无需数据迁移（该字段仅用于标记，无业务依赖）