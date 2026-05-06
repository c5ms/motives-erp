# 第一轮：Settlement 字段规范化检查清单

## 一、修改前检查

- [ ] 确认当前代码已提交
- [ ] 确认数据库已备份
- [ ] 确认测试环境可用

## 二、后端实体修改检查

### 2.1 字段名修改

- [ ] BulkMaterialCost.settlement → purchaseSettlement
- [ ] MaterialBatch.settlement → purchaseSettlement
- [ ] MaterialInboundLedger.settlement → purchaseSettlement
- [ ] MaterialReceipt.settlement → purchaseSettlement
- [ ] PurchaseSettlementFee.settlement → purchaseSettlement
- [ ] ProductionSettlementFee.settlement → productionSettlement

### 2.2 @JoinColumn 修改

- [ ] BulkMaterialCost: settlement_id → purchase_settlement_id
- [ ] MaterialBatch: settlement_id → purchase_settlement_id
- [ ] MaterialInboundLedger: settlement_id → purchase_settlement_id
- [ ] MaterialReceipt: settlement_id → purchase_settlement_id
- [ ] PurchaseSettlementFee: settlement_id → purchase_settlement_id
- [ ] ProductionSettlementFee: settlement_id → production_settlement_id

## 三、数据库迁移检查

- [ ] 迁移脚本文件名正确
- [ ] ALTER TABLE 语句正确
- [ ] 列名修改顺序正确
- [ ] 在测试环境执行成功

## 四、后端 DTO 修改检查

- [ ] BulkMaterialCostDto 字段名正确
- [ ] MaterialBatchDto 字段名正确
- [ ] MaterialInboundLedgerDto 字段名正确
- [ ] MaterialReceiptDto 字段名正确
- [ ] PurchaseSettlementFeeDto 字段名正确
- [ ] ProductionSettlementFeeDto 字段名正确

## 五、后端 Converter 修改检查

- [ ] BulkMaterialCostConverter 映射正确
- [ ] MaterialBatchConverter 映射正确
- [ ] MaterialInboundLedgerConverter 映射正确
- [ ] MaterialReceiptConverter 映射正确
- [ ] PurchaseSettlementFeeConverter 映射正确
- [ ] ProductionSettlementFeeConverter 映射正确

## 六、后端 Service/Manager 修改检查

- [ ] 所有 `.getSettlement()` 调用已替换
- [ ] 所有 `.setSettlement(` 调用已替换
- [ ] 无遗漏的引用

## 七、前端 TypeScript 修改检查

- [ ] BulkMaterialCostDto.ts 字段名正确
- [ ] MaterialBatchDto.ts 字段名正确
- [ ] MaterialInboundLedgerDto.ts 字段名正确
- [ ] PurchaseSettlementFeeDto.ts 字段名正确
- [ ] ProductionSettlementFeeDto.ts 字段名正确

## 八、前端 Vue 组件修改检查

- [ ] 所有 `.settlement` 引用已替换
- [ ] 所有 `settlementId` 引用已替换
- [ ] el-table prop 属性正确
- [ ] 无遗漏的引用

## 九、编译检查

- [ ] 后端编译成功：`./mvnw clean compile`
- [ ] 后端测试通过：`./mvnw test`
- [ ] 前端类型检查通过：`npm run typecheck`
- [ ] 前端构建成功：`npm run build`

## 十、功能验证

- [ ] 采购结算单创建成功
- [ ] 采购结算单编辑成功
- [ ] 加工费结算单创建成功
- [ ] 加工费结算单编辑成功
- [ ] 收料单关联结算单成功
- [ ] 批次关联结算单成功
