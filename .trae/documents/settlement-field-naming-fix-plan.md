# 字段命名歧义修复计划（方案 B）

## 一、修复目标

解决 `settlement` 字段命名歧义问题：
- PurchaseSettlement 类型的字段改为 `purchaseSettlement`
- ProductionSettlement 类型的字段改为 `productionSettlement`

## 二、影响范围分析

### 2.1 实体字段修改（6 个实体）

| 实体 | 当前字段 | 类型 | 目标字段 | 数据库列名 |
|------|---------|------|---------|-----------|
| BulkMaterialCost | `settlement` | PurchaseSettlement | `purchaseSettlement` | `settlement_id` → `purchase_settlement_id` |
| MaterialBatch | `settlement` | PurchaseSettlement | `purchaseSettlement` | `settlement_id` → `purchase_settlement_id` |
| MaterialInboundLedger | `settlement` | PurchaseSettlement | `purchaseSettlement` | `settlement_id` → `purchase_settlement_id` |
| MaterialReceipt | `settlement` | PurchaseSettlement | `purchaseSettlement` | `settlement_id` → `purchase_settlement_id` |
| PurchaseSettlementFee | `settlement` | PurchaseSettlement | `purchaseSettlement` | `settlement_id` → `purchase_settlement_id` |
| ProductionSettlementFee | `settlement` | ProductionSettlement | `productionSettlement` | `settlement_id` → `production_settlement_id` |

### 2.2 后端 DTO 修改（预估 18 个文件）

| DTO 类 | 字段修改 |
|--------|---------|
| BulkMaterialCostDto | `settlementId` → `purchaseSettlementId`<br>`settlement` → `purchaseSettlement` |
| MaterialBatchDto | `settlementId` → `purchaseSettlementId`<br>`settlement` → `purchaseSettlement` |
| MaterialInboundLedgerDto | `settlementId` → `purchaseSettlementId`<br>`settlement` → `purchaseSettlement` |
| MaterialReceiptDto | `settlementId` → `purchaseSettlementId`<br>`settlement` → `purchaseSettlement` |
| PurchaseSettlementFeeDto | `settlementId` → `purchaseSettlementId`<br>`settlement` → `purchaseSettlement` |
| ProductionSettlementFeeDto | `settlementId` → `productionSettlementId`<br>`settlement` → `productionSettlement` |

### 2.3 后端 Converter 修改（预估 6 个文件）

- BulkMaterialCostConverter
- MaterialBatchConverter
- MaterialInboundLedgerConverter
- MaterialReceiptConverter
- PurchaseSettlementFeeConverter
- ProductionSettlementFeeConverter

### 2.4 后端 Service/Manager 修改（预估 12 个文件）

需要搜索所有使用 `getSettlement()` 和 `setSettlement()` 的地方

### 2.5 前端 TypeScript 修改（预估 6 个文件）

- BulkMaterialCostDto.ts
- MaterialBatchDto.ts
- MaterialInboundLedgerDto.ts
- MaterialReceiptDto.ts
- PurchaseSettlementFeeDto.ts
- ProductionSettlementFeeDto.ts

### 2.6 前端 Vue 组件修改（预估 24 个文件）

需要搜索所有使用 `settlement` 字段的组件

### 2.7 数据库迁移脚本（1 个文件）

- V20260502.6__rename_settlement_foreign_key_columns.sql

## 三、实施步骤

### 阶段一：后端实体字段修改

#### 步骤 1.1：修改实体字段名和 @JoinColumn

**文件清单**：
1. `BulkMaterialCost.java`
   - 字段名：`settlement` → `purchaseSettlement`
   - @JoinColumn：`settlement_id` → `purchase_settlement_id`

2. `MaterialBatch.java`
   - 字段名：`settlement` → `purchaseSettlement`
   - @JoinColumn：`settlement_id` → `purchase_settlement_id`

3. `MaterialInboundLedger.java`
   - 字段名：`settlement` → `purchaseSettlement`
   - @JoinColumn：`settlement_id` → `purchase_settlement_id`

4. `MaterialReceipt.java`
   - 字段名：`settlement` → `purchaseSettlement`
   - @JoinColumn：`settlement_id` → `purchase_settlement_id`

5. `PurchaseSettlementFee.java`
   - 字段名：`settlement` → `purchaseSettlement`
   - @JoinColumn：`settlement_id` → `purchase_settlement_id`

6. `ProductionSettlementFee.java`
   - 字段名：`settlement` → `productionSettlement`
   - @JoinColumn：`settlement_id` → `production_settlement_id`

#### 步骤 1.2：创建数据库迁移脚本

**文件**：`V20260502.6__rename_settlement_foreign_key_columns.sql`

```sql
-- PurchaseSettlement 外键列重命名
ALTER TABLE bulk_material_cost CHANGE COLUMN settlement_id purchase_settlement_id BIGINT NULL;
ALTER TABLE material_batch CHANGE COLUMN settlement_id purchase_settlement_id BIGINT NULL;
ALTER TABLE material_inbound_ledger CHANGE COLUMN settlement_id purchase_settlement_id BIGINT NULL;
ALTER TABLE material_receipt CHANGE COLUMN settlement_id purchase_settlement_id BIGINT NULL;
ALTER TABLE purchase_settlement_fee CHANGE COLUMN settlement_id purchase_settlement_id BIGINT NULL;

-- ProductionSettlement 外键列重命名
ALTER TABLE production_settlement_fee CHANGE COLUMN settlement_id production_settlement_id BIGINT NULL;
```

### 阶段二：后端 DTO 修改

#### 步骤 2.1：修改 DTO 字段名

**文件清单**：
1. `BulkMaterialCostDto.java`
   - `settlementId` → `purchaseSettlementId`
   - `settlement` → `purchaseSettlement`

2. `MaterialBatchDto.java`
   - `settlementId` → `purchaseSettlementId`
   - `settlement` → `purchaseSettlement`

3. `MaterialInboundLedgerDto.java`
   - `settlementId` → `purchaseSettlementId`
   - `settlement` → `purchaseSettlement`

4. `MaterialReceiptDto.java`
   - `settlementId` → `purchaseSettlementId`
   - `settlement` → `purchaseSettlement`

5. `PurchaseSettlementFeeDto.java`
   - `settlementId` → `purchaseSettlementId`
   - `settlement` → `purchaseSettlement`

6. `ProductionSettlementFeeDto.java`
   - `settlementId` → `productionSettlementId`
   - `settlement` → `productionSettlement`

### 阶段三：后端 Converter 修改

#### 步骤 3.1：更新 Converter 映射

**文件清单**：
1. `BulkMaterialCostConverter.java`
2. `MaterialBatchConverter.java`
3. `MaterialInboundLedgerConverter.java`
4. `MaterialReceiptConverter.java`
5. `PurchaseSettlementFeeConverter.java`
6. `ProductionSettlementFeeConverter.java`

### 阶段四：后端 Service/Manager 修改

#### 步骤 4.1：搜索并替换所有使用旧字段名的地方

**搜索模式**：
- `.getSettlement()` → `.getPurchaseSettlement()` 或 `.getProductionSettlement()`
- `.setSettlement(` → `.setPurchaseSettlement(` 或 `.setProductionSettlement(`

**预估文件**：
- BulkMaterialCostService
- MaterialBatchService
- MaterialInboundLedgerService
- MaterialReceiptService
- PurchaseSettlementService
- ProductionSettlementService
- LedgerManager
- 其他相关 Manager

### 阶段五：前端 TypeScript 修改

#### 步骤 5.1：修改 DTO 接口定义

**文件清单**：
1. `BulkMaterialCostDto.ts`
   - `settlementId` → `purchaseSettlementId`
   - `settlement` → `purchaseSettlement`

2. `MaterialBatchDto.ts`
   - `settlementId` → `purchaseSettlementId`
   - `settlement` → `purchaseSettlement`

3. `MaterialInboundLedgerDto.ts`
   - `settlementId` → `purchaseSettlementId`
   - `settlement` → `purchaseSettlement`

4. `MaterialReceiptDto.ts`
   - `settlementId` → `purchaseSettlementId`
   - `settlement` → `purchaseSettlement`

5. `PurchaseSettlementFeeDto.ts`
   - `settlementId` → `purchaseSettlementId`
   - `settlement` → `purchaseSettlement`

6. `ProductionSettlementFeeDto.ts`
   - `settlementId` → `productionSettlementId`
   - `settlement` → `productionSettlement`

### 阶段六：前端 Vue 组件修改

#### 步骤 6.1：搜索并替换所有使用旧字段名的地方

**搜索模式**：
- `.settlement` → `.purchaseSettlement` 或 `.productionSettlement`
- `settlementId` → `purchaseSettlementId` 或 `productionSettlementId`
- el-table prop 中的 `settlement.` → `purchaseSettlement.` 或 `productionSettlement.`

**预估文件**：
- MaterialReceiptMgr.vue
- MaterialBatchMgr.vue
- MaterialInboundLedgerMgr.vue
- BulkMaterialCostMgr.vue
- PurchaseSettlementMgr.vue
- ProductionSettlementMgr.vue
- 相关详情页和编辑页

### 阶段七：验证

#### 步骤 7.1：后端验证

```bash
cd motives-erp-service
./mvnw clean compile
./mvnw test
```

#### 步骤 7.2：前端验证

```bash
cd motives-erp-ui
npm run typecheck
npm run build
```

#### 步骤 7.3：数据库验证

- 检查迁移脚本执行成功
- 验证外键列名正确

## 四、风险评估

| 风险项 | 影响 | 缓解措施 |
|--------|------|---------|
| 遗漏某些使用旧字段名的地方 | 编译错误 | 使用 GitNexus 影响分析工具 |
| 数据库迁移失败 | 数据不一致 | 先备份数据库，测试环境验证 |
| 前端类型错误 | 运行时错误 | TypeScript 严格模式检查 |

## 五、回滚方案

如果出现问题，可以：
1. 回滚代码修改
2. 执行反向数据库迁移脚本
3. 恢复前端构建

## 六、预计工作量

- 后端修改：1.5 小时
- 前端修改：1 小时
- 测试验证：0.5 小时
- **总计**：3 小时
