# 删除 ShipmentOrderEdit 申报要素补充功能 Spec

## Why
出运委托页面上的申报要素补充功能（品牌、境内货源地、项号、HS编码、规格型号等）不再需要在出运委托页面维护，需要从前端和后端删除。

## What Changes
- **前端**：删除 ShipmentOrderElements.vue 组件
- **前端**：删除 ShipmentOrderEdit.vue 中对 ShipmentOrderElements 的引用
- **后端**：删除 ShipmentOrderService 中申报要素相关方法
- **后端**：删除 ShipmentOrderController 中申报要素相关 API
- **前端**：删除 shipmentOrderApi 中申报要素相关 API 调用

## Impact
- Affected code:
  - `motives-erp-ui/src/application/view/domain/delivery/ShipmentOrderElements.vue`（删除）
  - `motives-erp-ui/src/application/view/domain/delivery/ShipmentOrderEdit.vue`（移除引用）
  - `motives-erp-service/src/main/java/com/motiveschina/erp/application/service/ShipmentOrderService.java`（删除方法）
  - `motives-erp-service/src/main/java/com/motiveschina/erp/application/controller/ShipmentOrderController.java`（删除 API）
  - `motives-erp-ui/src/application/api/shipmentOrderApi.ts`（删除 API 调用）

## REMOVED Requirements

### Requirement: 申报要素补充功能
**Reason**: 申报要素不再需要在出运委托页面维护
**Migration**: 删除相关组件、方法和 API

删除的方法：
- `ShipmentOrderService.updateMaterialShipment` - 更新物料出运申报要素
- `ShipmentOrderService.updateBulkShipments` - 更新大货出运申报要素
- `ShipmentOrderService.getMissingElements` - 获取缺失申报要素
- `ShipmentOrderService.getDeclarationElements` - 获取申报要素
- `ShipmentOrderService.updateElements` - 更新申报要素

删除的组件：
- `ShipmentOrderElements.vue` - 报关信息编辑组件

删除的 API：
- `GET /api/shipment-order/{id}/missing-elements`
- `GET /api/shipment-order/{id}/declaration-elements`
- `PUT /api/shipment-order/{id}/elements`
- `PUT /api/shipment-order/{id}/material-shipments`
- `PUT /api/shipment-order/{id}/bulk-shipments`（申报要素部分）