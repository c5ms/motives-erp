# Tasks

## 领域层（Domain）

- [x] Task 1: 修复 PurchaseOrder 关联字段（9个文件）
  - [x] Task 1.1: 修复 BulkMaterialCost.contract → purchaseOrder
  - [x] Task 1.2: 修复 MaterialIntercompanyLedger.contract → purchaseOrder
  - [x] Task 1.3: 修复 MaterialInboundLedger.contract → purchaseOrder
  - [x] Task 1.4: 修复 MaterialReceipt.order → purchaseOrder
  - [x] Task 1.5: 修复 PurchaseOrderEntry.order → purchaseOrder
  - [x] Task 1.6: 修复 MaterialShipment.contract → purchaseOrder
  - [x] Task 1.7: 修复 PurchaseOrderFee.order → purchaseOrder
  - [x] Task 1.8: 修复 PurchaseSchedule.order → purchaseOrder
  - [x] Task 1.9: 修复 PurchaseSettlement.contract → purchaseOrder

- [x] Task 2: 修复 PurchaseOrderEntry 关联字段（2个文件）
  - [x] Task 2.1: 修复 MaterialBatch.contractEntry → purchaseOrderEntry
  - [x] Task 2.2: 修复 PurchaseSchedule.orderEntry → purchaseOrderEntry

- [x] Task 3: 修复 PurchaseSettlement 列名（5个文件）
  - [x] Task 3.1: 修复 BulkMaterialCost.settlement 列名
  - [x] Task 3.2: 修复 MaterialInboundLedger.settlement 列名
  - [x] Task 3.3: 修复 MaterialReceipt.settlement 列名
  - [x] Task 3.4: 修复 MaterialBatch.settlement 列名
  - [x] Task 3.5: 修复 PurchaseSettlementFee.settlement 列名

- [x] Task 4: 修复 ProductionSchedule 关联字段（4个文件）
  - [x] Task 4.1: 修复 ProductionReport.schedule → productionSchedule
  - [x] Task 4.2: 修复 ProductionMaterialRequest.schedule → productionSchedule
  - [x] Task 4.3: 修复 ProductionContractFee.schedule → productionSchedule
  - [x] Task 4.4: 修复 ProductionScheduleItem.schedule → productionSchedule

- [x] Task 5: 修复 ProductionSettlement 列名（1个文件）
  - [x] Task 5.1: 修复 ProductionSettlementFee.settlement 列名

- [x] Task 6: 修复 DeliveryBookingSettlement 列名（2个文件）
  - [x] Task 6.1: 修复 DeliveryBookingSettlementFee.settlement 列名
  - [x] Task 6.2: 修复 DeliveryBookingFee.settlement 列名

## 应用层（Application）

- [ ] Task 7: 修复 DTO/VO/Query/Command 字段名
  - [ ] Task 7.1: 修复 PurchaseOrderEntryDto
  - [ ] Task 7.2: 修复 PurchaseOrderFeeDto
  - [ ] Task 7.3: 修复 PurchaseSettlementDto
  - [ ] Task 7.4: 修复 MaterialReceiptDto
  - [ ] Task 7.5: 修复 MaterialBatchDto
  - [ ] Task 7.6: 修复 ProductionReportDto
  - [ ] Task 7.7: 修复 ProductionScheduleDto
  - [ ] Task 7.8: 修复其他相关 DTO

- [ ] Task 8: 修复 Converter 字段访问代码
  - [ ] Task 8.1: 修复 PurchaseOrderConverter
  - [ ] Task 8.2: 修复 PurchaseOrderFeeConverter
  - [ ] Task 8.3: 修复 PurchaseSettlementConverter
  - [ ] Task 8.4: 修复 MaterialReceiptConverter
  - [ ] Task 8.5: 修复 MaterialBatchConverter
  - [ ] Task 8.6: 修复 ProductionReportConverter
  - [ ] Task 8.7: 修复 ProductionScheduleConverter
  - [ ] Task 8.8: 修复其他相关 Converter

- [ ] Task 9: 修复 Service/Manager 字段访问代码
  - [ ] Task 9.1: 修复 PurchaseOrderService
  - [ ] Task 9.2: 修复 MaterialReceiptService
  - [ ] Task 9.3: 修复 PurchaseSettlementService
  - [ ] Task 9.4: 修复 ProductionReportService
  - [ ] Task 9.5: 修复 ProductionScheduleService
  - [ ] Task 9.6: 修复其他相关 Service/Manager

## 前端（UI）

- [ ] Task 10: 修复前端 DTO（TypeScript）
  - [ ] Task 10.1: 修复 PurchaseOrderEntryDto.ts
  - [ ] Task 10.2: 修复 PurchaseOrderFeeDto.ts
  - [ ] Task 10.3: 修复 PurchaseSettlementDto.ts
  - [ ] Task 10.4: 修复 MaterialReceiptDto.ts
  - [ ] Task 10.5: 修复 MaterialBatchDto.ts
  - [ ] Task 10.6: 修复 ProductionReportDto.ts
  - [ ] Task 10.7: 修复 ProductionScheduleDto.ts
  - [ ] Task 10.8: 修复其他相关 DTO

- [ ] Task 11: 修复前端 Vue 组件
  - [ ] Task 11.1: 修复 PurchaseOrderEdit.vue
  - [ ] Task 11.2: 修复 MaterialReceiptEdit.vue
  - [ ] Task 11.3: 修复 PurchaseSettlementEdit.vue
  - [ ] Task 11.4: 修复 ProductionReportEdit.vue
  - [ ] Task 11.5: 修复 ProductionScheduleEdit.vue
  - [ ] Task 11.6: 修复其他相关 Vue 组件

## 数据库迁移

- [x] Task 12: 创建数据库迁移脚本
  - [x] Task 12.1: 创建 V20260502.5__rename_entity_foreign_key_columns.sql

## 验证

- [ ] Task 13: 验证编译
  - [ ] Task 13.1: 后端编译测试
  - [ ] Task 13.2: 前端类型检查

# Task Dependencies

- Task 7 依赖于 Task 1-6（领域层修改完成后才能修改 DTO）
- Task 8 依赖于 Task 1-6（领域层修改完成后才能修改 Converter）
- Task 9 依赖于 Task 1-6（领域层修改完成后才能修改 Service/Manager）
- Task 10 依赖于 Task 7（后端 DTO 修改完成后才能修改前端 DTO）
- Task 11 依赖于 Task 10（前端 DTO 修改完成后才能修改 Vue 组件）
- Task 12 可以与 Task 1-6 并行执行
- Task 13 依赖于所有其他任务完成
