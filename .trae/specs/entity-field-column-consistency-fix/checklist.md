# Checklist

## 领域层（Domain）

- [ ] BulkMaterialCost 字段名和列名已修复
- [ ] MaterialIntercompanyLedger 字段名和列名已修复
- [ ] MaterialInboundLedger 字段名和列名已修复
- [ ] MaterialReceipt 字段名和列名已修复
- [ ] MaterialBatch 字段名和列名已修复
- [ ] PurchaseOrderEntry 字段名和列名已修复
- [ ] PurchaseOrderFee 字段名和列名已修复
- [ ] PurchaseSchedule 字段名和列名已修复
- [ ] MaterialShipment 字段名和列名已修复
- [ ] PurchaseSettlement 字段名和列名已修复
- [ ] PurchaseSettlementFee 列名已修复
- [ ] ProductionReport 字段名和列名已修复
- [ ] ProductionMaterialRequest 字段名和列名已修复
- [ ] ProductionContractFee 字段名和列名已修复
- [ ] ProductionScheduleItem 字段名和列名已修复
- [ ] ProductionSettlementFee 列名已修复
- [ ] DeliveryBookingSettlementFee 列名已修复
- [ ] DeliveryBookingFee 列名已修复

## 应用层（Application）

- [ ] 所有 DTO/VO/Query/Command 字段名已更新
- [ ] 所有 Converter 字段访问代码已更新
- [ ] 所有 Service/Manager 字段访问代码已更新

## 前端（UI）

- [ ] 所有 TypeScript DTO 字段名已更新
- [ ] 所有 Vue 组件字段访问代码已更新

## 数据库迁移

- [ ] 数据库迁移脚本已创建
- [ ] 迁移脚本包含所有外键列重命名

## 验证

- [ ] 后端编译测试通过
- [ ] 前端类型检查通过
- [ ] 所有字段名遵循命名规范（至少2个单词）
- [ ] 所有字段名与类型名保持一致
- [ ] 所有列名与字段名匹配
