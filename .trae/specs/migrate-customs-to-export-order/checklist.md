# Checklist

## 后端检查

- [x] ExportOrder实体新增报关单关联字段
- [x] ExportOrderService新增申报信息更新方法（listCustomsMaterials、updateMaterialCustomsInfo、listBulkShipments、updateCustomsInfo）
- [x] ExportOrderService新增报关单生成方法（previewDocuments、generateDocuments、listDocuments、exportDocument）
- [x] ExportOrderService新增完成报关方法（completeCustoms）
- [x] ExportOrderController新增API端点（遵循 `exportOrder.xxx` 命名规范）
- [x] 后端编译通过
- [x] 后端单元测试通过

## 前端检查

- [x] ExportOrderMaterialElements.vue组件创建完成
- [x] ExportOrderBulkCustomsInfo.vue组件创建完成
- [x] ExportOrderDocuments.vue组件创建完成
- [x] ExportOrderEdit.vue页面Tab页新增完成
- [x] 前端API方法新增完成
- [x] 前端类型检查通过

## 功能检查

- [x] 物料出口单可补充申报要素（HS编码、申报要素、报关单位）
- [x] 大货出口单可补充申报信息（项号、备案号、项序号）
- [x] 报关单预览功能正常（显示报关单头、商品明细）
- [x] 报关单生成功能正常（保存到数据库）
- [x] Excel导出功能正常（发票、箱单、合同、报关单、申报要素）
- [x] 完成报关按钮功能正常（状态流转、台账生成）
- [x] 报关受理所有功能可由出口单替代

## 兼容性检查

- [x] 现有报关受理数据不受影响
- [x] 现有报关受理功能仍可使用（标记过时）
- [x] 新旧功能数据结构兼容
