# Checklist

## 后端清理
- [x] DeliveryBookingController 中无关务相关接口
- [x] DeliveryBookingService 中无关务相关方法
- [x] DeliveryBookingDocumentBuilder.java 已删除
- [x] DeliveryBookingExcelFiller.java 已删除
- [x] DeliveryBookingExportAggregator.java 已删除
- [x] DeliveryBookingExportContext.java 已删除
- [x] DeliveryBookingFile.java 已删除
- [x] DeliveryBookingFileRepository.java 已删除
- [x] DeliveryBookingFileConverter.java 已删除
- [x] DeliveryBookingFileDto.java 已删除
- [x] DeliveryBooking 实体中无 files 关联字段

## 前端清理
- [x] DeliveryBookingDocuments.vue 已删除
- [x] DeliveryBookingDeclarationElementsDialog.vue 已删除
- [x] DeliveryBookingEdit.vue 中无 DeliveryBookingDocuments 引用
- [x] deliveryBookingApi.ts 中无关务相关接口
- [x] DeliveryBookingShipments.vue 中无加贸手册编辑功能

## 验证
- [x] 后端测试通过（./mvnw test）
- [x] 前端类型检查通过（npm run typecheck）