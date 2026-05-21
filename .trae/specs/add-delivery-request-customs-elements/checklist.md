# Checklist

## 后端验证

- [x] `DeliveryRequestService.java` 包含 `getMissingElements` 方法
- [x] `DeliveryRequestService.java` 包含 `getDeclarationElements` 方法
- [x] `DeliveryRequestService.java` 包含 `updateElements` 方法
- [x] `DeliveryRequestController.java` 包含三个新端点
- [x] 后端编译通过

## 前端验证

- [x] `deliveryRequestApi.ts` 包含三个新 API 方法
- [x] `DeliveryRequestElements.vue` 组件已创建
- [x] `DeliveryRequestEdit.vue` 已引入报关信息面板
- [x] 前端类型检查通过

## 功能验证

- [ ] 出运委托详情页显示报关信息面板
- [ ] 点击编辑按钮可进入行编辑模式
- [ ] 保存后报关信息写入款式/物料主数据
- [ ] 报关受理页面可查看已保存的报关信息
