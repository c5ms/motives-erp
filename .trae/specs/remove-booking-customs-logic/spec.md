# 移除出运订舱关务逻辑 Spec

## Why
关务功能已全部迁移到报关受理模块（CustomsDeclaration），出运订舱（DeliveryBooking）中的关务相关代码已成为冗余代码，需要清理以保持职责清晰：订舱只负责物流功能，报关受理负责关务功能。

## What Changes
- 移除 DeliveryBookingController 中的关务相关接口
- 移除 DeliveryBookingService 中的关务相关方法
- 移除 DeliveryBooking 相关的关务支持类（DocumentBuilder、ExcelFiller、ExportAggregator、ExportContext）
- 移除 DeliveryBookingFile 实体及相关 Repository、Converter
- 移除前端 DeliveryBookingDocuments.vue、DeliveryBookingDeclarationElementsDialog.vue
- 移除前端 deliveryBookingApi.ts 中的关务相关接口
- 清理 DeliveryBooking 实体中的 files 关联（关务单据）

## Impact
- Affected specs: DeliveryBooking 模块职责边界
- Affected code:
  - 后端: DeliveryBookingController, DeliveryBookingService, DeliveryBookingFile, DeliveryBookingFileRepository, DeliveryBookingConverter, DeliveryBookingDocumentBuilder, DeliveryBookingExcelFiller, DeliveryBookingExportAggregator, DeliveryBookingExportContext
  - 前端: DeliveryBookingDocuments.vue, DeliveryBookingDeclarationElementsDialog.vue, deliveryBookingApi.ts, DeliveryBookingEdit.vue

## ADDED Requirements
### Requirement: 订舱职责边界
出运订舱模块 SHALL 只负责物流相关功能，不包含关务功能。

#### Scenario: 订舱功能范围
- **WHEN** 用户使用出运订舱模块
- **THEN** 只能进行物流相关操作：订舱创建、委托添加/移除、运输成本管理、费用分摊、成本核算、物料到仓标记

## REMOVED Requirements
### Requirement: 订舱关务功能
**Reason**: 关务功能已迁移到报关受理模块（CustomsDeclaration）
**Migration**: 所有关务操作通过报关受理模块进行

移除以下功能：
1. 单据生成（generateDocuments）
2. 单据列表（listDocuments）
3. 单据导出（exportDocument）
4. 报关商品列表（listDeclarationGoods）
5. 申报要素更新（updateDeclarationElement、updateDeclarationElements）
6. 获取最新申报要素模板（getLatestDeclarationElementTemplate）
7. 加贸手册更新（updateBulkShipmentEmlItemNo、updateMaterialShipmentEmlItemNo）