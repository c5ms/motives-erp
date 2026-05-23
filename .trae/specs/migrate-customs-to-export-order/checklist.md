# Checklist

## 后端检查

- [ ] ExportOrder实体新增报关单关联字段
- [ ] ExportOrderDocumentBuilder服务类创建完成
- [ ] ExportOrderExcelFiller服务类创建完成
- [ ] ExportOrderService新增报关相关方法
- [ ] ExportOrderController新增API端点
- [ ] DTO和Command类创建完成
- [ ] 后端编译通过
- [ ] 后端单元测试通过

## 前端检查

- [ ] ExportOrderMaterialElements.vue组件创建完成
- [ ] ExportOrderBulkCustomsInfo.vue组件创建完成
- [ ] ExportOrderDocuments.vue组件创建完成
- [ ] ExportOrderEdit.vue页面Tab页新增完成
- [ ] 前端API方法新增完成
- [ ] 前端类型检查通过

## 功能检查

- [ ] 物料出口单可补充申报要素（HS编码、申报要素、报关单位）
- [ ] 大货出口单可补充申报信息（项号、备案号、项序号）
- [ ] 报关单预览功能正常（显示报关单头、商品明细）
- [ ] 报关单生成功能正常（保存到数据库）
- [ ] Excel导出功能正常（发票、箱单、合同、报关单、申报要素）
- [ ] 完成报关按钮功能正常（状态流转、台账生成）
- [ ] 报关受理所有功能可由出口单替代

## 兼容性检查

- [ ] 现有报关受理数据不受影响
- [ ] 现有报关受理功能仍可使用（标记过时）
- [ ] 新旧功能数据结构兼容
