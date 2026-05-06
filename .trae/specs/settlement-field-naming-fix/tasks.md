# Tasks

## 任务 1：修改后端实体字段（6 个文件） ✅

- [x] 修改 BulkMaterialCost.java
  - [x] 字段名：`settlement` → `purchaseSettlement`
  - [x] @JoinColumn：`purchase_settlement_id`（已正确）

- [x] 修改 MaterialBatch.java
  - [x] 字段名：`settlement` → `purchaseSettlement`
  - [x] @JoinColumn：`purchase_settlement_id`（已正确）

- [x] 修改 MaterialInboundLedger.java
  - [x] 字段名：`settlement` → `purchaseSettlement`
  - [x] @JoinColumn：`purchase_settlement_id`（已正确）

- [x] 修改 MaterialReceipt.java
  - [x] 字段名：`settlement` → `purchaseSettlement`
  - [x] @JoinColumn：`purchase_settlement_id`（已正确）

- [x] 修改 PurchaseSettlementFee.java
  - [x] 字段名：`settlement` → `purchaseSettlement`
  - [x] @JoinColumn：`purchase_settlement_id`（已正确）

- [x] 修改 ProductionSettlementFee.java
  - [x] 字段名：`settlement` → `productionSettlement`
  - [x] @JoinColumn：`production_settlement_id`（已正确）

## 任务 2：创建数据库迁移脚本 ~~跳过~~

- [x] ~~创建 V20260502.6__rename_settlement_foreign_key_columns.sql~~
  - **跳过原因**：@JoinColumn 中的列名已经是正确的 `purchase_settlement_id` 和 `production_settlement_id`，无需修改数据库

## 任务 3：修改后端 DTO（6 个文件）

- [ ] 修改 BulkMaterialCostDto.java
  - [ ] `settlementId` → `purchaseSettlementId`
  - [ ] `settlement` → `purchaseSettlement`

- [ ] 修改 MaterialBatchDto.java
  - [ ] `settlementId` → `purchaseSettlementId`
  - [ ] `settlement` → `purchaseSettlement`

- [ ] 修改 MaterialInboundLedgerDto.java
  - [ ] `settlementId` → `purchaseSettlementId`
  - [ ] `settlement` → `purchaseSettlement`

- [ ] 修改 MaterialReceiptDto.java
  - [ ] `settlementId` → `purchaseSettlementId`
  - [ ] `settlement` → `purchaseSettlement`

- [ ] 修改 PurchaseSettlementFeeDto.java
  - [ ] `settlementId` → `purchaseSettlementId`
  - [ ] `settlement` → `purchaseSettlement`

- [ ] 修改 ProductionSettlementFeeDto.java
  - [ ] `settlementId` → `productionSettlementId`
  - [ ] `settlement` → `productionSettlement`

## 任务 4：修改后端 Converter（6 个文件）

- [ ] 修改 BulkMaterialCostConverter.java
- [ ] 修改 MaterialBatchConverter.java
- [ ] 修改 MaterialInboundLedgerConverter.java
- [ ] 修改 MaterialReceiptConverter.java
- [ ] 修改 PurchaseSettlementFeeConverter.java
- [ ] 修改 ProductionSettlementFeeConverter.java

## 任务 5：修改后端 Service/Manager

- [ ] 搜索所有 `.getSettlement()` 调用
- [ ] 替换为 `.getPurchaseSettlement()` 或 `.getProductionSettlement()`
- [ ] 搜索所有 `.setSettlement(` 调用
- [ ] 替换为 `.setPurchaseSettlement(` 或 `.setProductionSettlement(`

## 任务 6：修改前端 TypeScript（5 个文件）

- [ ] 修改 BulkMaterialCostDto.ts
  - [ ] `settlementId` → `purchaseSettlementId`
  - [ ] `settlement` → `purchaseSettlement`

- [ ] 修改 MaterialBatchDto.ts
  - [ ] `settlementId` → `purchaseSettlementId`
  - [ ] `settlement` → `purchaseSettlement`

- [ ] 修改 MaterialInboundLedgerDto.ts
  - [ ] `settlementId` → `purchaseSettlementId`
  - [ ] `settlement` → `purchaseSettlement`

- [ ] 修改 PurchaseSettlementFeeDto.ts
  - [ ] `settlementId` → `purchaseSettlementId`
  - [ ] `settlement` → `purchaseSettlement`

- [ ] 修改 ProductionSettlementFeeDto.ts
  - [ ] `settlementId` → `productionSettlementId`
  - [ ] `settlement` → `productionSettlement`

## 任务 7：修改前端 Vue 组件

- [ ] 搜索所有 `.settlement` 引用
- [ ] 替换为 `.purchaseSettlement` 或 `.productionSettlement`
- [ ] 搜索所有 `settlementId` 引用
- [ ] 替换为 `purchaseSettlementId` 或 `productionSettlementId`
- [ ] 检查 el-table prop 属性

## 任务 8：验证

- [ ] 后端编译：`./mvnw clean compile`
- [ ] 后端测试：`./mvnw test`
- [ ] 前端类型检查：`npm run typecheck`
- [ ] 前端构建：`npm run build`

# Task Dependencies

- 任务 2 依赖任务 1（已跳过）
- 任务 3 依赖任务 1
- 任务 4 依赖任务 3
- 任务 5 依赖任务 1
- 任务 6 依赖任务 3
- 任务 7 依赖任务 6
- 任务 8 依赖所有其他任务
