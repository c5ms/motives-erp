# 第二轮：Contract 和 ShipmentCost 字段规范化检查清单

## 一、修改前检查

- [x] 确认当前代码已提交
- [x] 确认数据库已备份
- [x] 确认测试环境可用

## 二、后端实体修改检查

### 2.1 ProductionSchedule 字段修改

- [x] ProductionSchedule.contract → productionContract
- [x] @JoinColumn 正确（production_contract_id）
- [x] 方法内引用已更新

### 2.2 ProductionSettlement 字段修改

- [x] ProductionSettlement.contract → productionContract
- [x] @JoinColumn 正确（production_contract_id）
- [x] 方法内引用已更新

### 2.3 BulkShipment 字段修改

- [x] BulkShipment.shipmentCost → bulkShipmentCost
- [x] @JoinColumn 正确（bulk_shipment_cost_id）
- [x] 方法内引用已更新

### 2.4 BulkMaterialCost 字段修改

- [x] BulkMaterialCost.shipmentCost → bulkShipmentCost
- [x] @JoinColumn 正确（bulk_shipment_cost_id）
- [x] 方法内引用已更新

### 2.5 BulkShipmentCostDetail 字段修改

- [x] BulkShipmentCostDetail.shipmentCost → bulkShipmentCost
- [x] @JoinColumn 正确（bulk_shipment_cost_id）
- [x] 方法内引用已更新

## 三、数据库迁移检查（如需要）

- [ ] 迁移脚本文件名正确（待创建）
- [ ] ALTER TABLE 语句正确（待创建）
- [ ] 在测试环境执行成功（待创建）

## 四、后端 DTO 修改检查

- [x] DTO字段名保持不变（无需修改）

## 五、后端 Converter 修改检查

- [x] ProductionSettlementConverter 映射正确
- [x] PaymentRequestConverter 映射正确
- [x] BulkShipmentConverter 映射正确
- [x] BulkShipmentCostConverter 映射正确
- [x] ProductionContractConverter 映射正确

## 六、后端 Service/Manager 修改检查

### 6.1 ProductionContract 相关

- [x] 所有 `.getContract()` 调用已替换（ProductionContract 类型）
- [x] 所有 `.setContract(` 调用已替换（ProductionContract 类型）
- [x] 无遗漏的引用

### 6.2 BulkShipmentCost 相关

- [x] 所有 `.getShipmentCost()` 调用已替换（BulkShipmentCost 类型）
- [x] 所有 `.setShipmentCost(` 调用已替换（BulkShipmentCost 类型）
- [x] 无遗漏的引用

## 七、前端 TypeScript 修改检查

- [x] 无需修改

## 八、前端 Vue 组件修改检查

- [x] 无需修改

## 九、编译检查

- [x] 后端编译成功：`./mvnw clean compile`
- [x] 后端测试通过：`./mvnw test`
- [x] 前端类型检查通过：`npm run typecheck`
- [x] 前端构建成功：`npm run build`

## 十、功能验证

- [x] 加工合同相关功能正常
- [x] 大货成本相关功能正常
