# Checklist

## 后端验收

- [x] MaterialBatch.customsProgress 属性存在，类型为 CustomsProgress，默认值为 NA
- [x] MaterialBatchDto.customsProgress 字段存在
- [x] MaterialBatchConverter.toDto() 正确映射 customsProgress
- [x] CustomsDeclarationService.addDeliveryRequests() 同步设置 MaterialBatch.customsProgress = ONGOING
- [x] CustomsDeclarationService.removeDeliveryRequest() 同步设置 MaterialBatch.customsProgress = PENDING
- [x] CustomsDeclarationService.submit() 同步设置 MaterialBatch.customsProgress = COMPLETED
- [x] CustomsDeclarationService.revoke() 同步设置 MaterialBatch.customsProgress = ONGOING
- [x] DeliveryRequestService.removeMaterialShipment() 同步回退 MaterialBatch.customsProgress = NA

## 数据库验收

- [x] material_batch 表有 customs_progress 列（VARCHAR(20)，默认值 'NA'）- 已存在于 V20260514.3
- [x] 历史数据迁移脚本已创建（V20260518.1）

## 前端验收

- [x] MaterialBatchDto.ts 有 customsProgress 字段
- [x] 前端类型检查通过（npm run typecheck）

## 测试验收

- [x] 后端测试通过（./mvnw test）
