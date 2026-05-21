# Checklist

## 后端验收

- [x] MaterialReceipt.customsProgress 属性存在，类型为 CustomsProgress，默认值为 NA
- [x] MaterialReceiptDto.customsProgress 字段存在
- [x] MaterialReceiptConverter.toDto() 正确映射 customsProgress
- [x] CustomsDeclarationService.addDeliveryRequests() 同步设置 MaterialReceipt.customsProgress = ONGOING
- [x] CustomsDeclarationService.removeDeliveryRequest() 同步设置 MaterialReceipt.customsProgress = PENDING
- [x] CustomsDeclarationService.submit() 同步设置 MaterialReceipt.customsProgress = COMPLETED
- [x] CustomsDeclarationService.revoke() 同步设置 MaterialReceipt.customsProgress = ONGOING
- [x] DeliveryRequestService.removeMaterialShipment() 同步回退 MaterialReceipt.customsProgress = NA

- [x] 后端测试通过（./mvnw test）

## 数据库验收

- [x] material_receipt 表有 customs_progress 列（VARCHAR(20），默认值 'NA'）
- [x] 历史数据迁移脚本已创建

## 前端验收

- [x] MaterialReceiptDto.ts 有 customsProgress 字段
- [x] MaterialReceiptEdit.vue 显示报关状态
- [x] MaterialReceiptMgr.vue 显示报关状态列
- [x] 前端类型检查通过（npm run typecheck）