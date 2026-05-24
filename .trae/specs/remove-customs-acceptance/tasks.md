# Tasks

## ✅ 已完成

- [x] Task 0: 风险评估确认
  - [x] SubTask 0.1: 确认财务逻辑迁移方案
  - [x] SubTask 0.2: 确认文档生成迁移方案
  - [x] SubTask 0.3: 确认数据迁移策略

## 第一阶段：迁移财务逻辑

- [x] Task 1: 迁移 LedgerManager 逻辑
  - [x] SubTask 1.1: 在 ExportOrderService.complete() 中调用 LedgerManager
  - [x] SubTask 1.2: 修改 LedgerManager 支持以 ExportOrder 为参数
  - [x] SubTask 1.3: 修改成本台账出账逻辑（使用 ExportOrder.status）

- [x] Task 2: 迁移 ProfitManager 逻辑
  - [x] SubTask 2.1: 在 ExportOrderService.complete() 中调用 ProfitManager
  - [x] SubTask 2.2: 修改 ProfitManager 支持以 ExportOrder 为参数
  - [x] SubTask 2.3: 修改利润账关联字段（添加 exportOrderId）

## 第二阶段：迁移文档生成

- [x] Task 3: 迁移文档生成逻辑
  - [x] SubTask 3.1: 创建 ExportOrderDocumentBuilder
  - [x] SubTask 3.2: 创建 ExportOrderExcelFiller
  - [x] SubTask 3.3: 在 ExportOrderService 中添加文档生成方法

## 第三阶段：验证

- [x] Task 4: 验证新流程
  - [x] SubTask 4.1: 后端编译通过
  - [x] SubTask 4.2: 前端类型检查通过

## 第四阶段：删除代码

- [x] Task 5: 删除后端代码（17 个文件）
  - [x] CustomsAcceptance.java
  - [x] CustomsAcceptanceStatus.java
  - [x] CustomsAcceptanceRepository.java
  - [x] CustomsAcceptanceService.java
  - [x] CustomsAcceptanceController.java
  - [x] CustomsAcceptanceConverter.java
  - [x] CustomsAcceptanceFileConverter.java
  - [x] CustomsAcceptanceQuery.java
  - [x] CustomsAcceptanceDto.java
  - [x] CustomsAcceptanceFileDto.java
  - [x] CustomsAcceptancePreviewDto.java
  - [x] CustomsAcceptanceDocumentBuilder.java
  - [x] CustomsAcceptanceExcelFiller.java
  - [x] CustomsAcceptanceExportAggregator.java
  - [x] CustomsAcceptanceExportContext.java
  - [x] ExportOrderDocumentBuilder.java（已迁移）
  - [x] ExportOrderExcelFiller.java（已迁移）

- [x] Task 6: 删除前端代码（11 个文件）
  - [x] CustomsAcceptanceMgr.vue
  - [x] CustomsAcceptanceEdit.vue
  - [x] CustomsAcceptanceRequests.vue
  - [x] CustomsAcceptanceShipments.vue
  - [x] CustomsAcceptanceDocuments.vue
  - [x] CustomsAcceptanceMaterialElements.vue
  - [x] customsAcceptanceApi.ts
  - [x] CustomsAcceptanceDto.ts
  - [x] CustomsAcceptanceFileDto.ts
  - [x] CustomsAcceptancePreviewDto.ts
  - [x] CustomsAcceptanceQuery.ts

## 第五阶段：数据库迁移

- [x] Task 7: 数据库迁移
  - [x] SubTask 7.1: 创建 V2026.05.25__remove_customs_acceptance.sql
  - [x] SubTask 7.2: 删除 customs_acceptance_id 列
  - [x] SubTask 7.3: 删除 customs_acceptance 表

# Task Dependencies

- Task 1, 2, 3 ✅ 在 Task 5 之前完成
- Task 4 ✅ 依赖 Task 1, 2, 3
- Task 5 ✅ 依赖 Task 4
- Task 6 ✅ 与 Task 5 并行
- Task 7 ✅ 依赖 Task 5, 6
