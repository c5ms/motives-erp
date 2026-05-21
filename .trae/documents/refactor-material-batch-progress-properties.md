# 重构 MaterialBatch 属性名计划

## 目标

将 `MaterialBatch` 实体的属性名从 `invoiceStatus`/`shipmentStatus` 重构为 `invoiceProgress`/`shipmentProgress`，使属性名与类型名保持一致。

## 当前状态

| 字段 | 当前名称 | 类型 | 目标名称 |
|------|---------|------|---------|
| 开票进度 | `invoiceStatus` | `InvoiceProgress` | `invoiceProgress` |
| 出运进度 | `shipmentStatus` | `ShipmentProgress` | `shipmentProgress` |

**注意**：数据库列名 `invoice_status` 和 `shipment_status` 保持不变（通过 `@Column` 注解显式指定）。

## 影响范围

### 后端文件（14个）

| 文件 | 修改内容 |
|------|---------|
| `MaterialBatch.java` | 字段名、getter/setter |
| `MaterialBatchDto.java` | 字段名、getter/setter |
| `MaterialBatchQuery.java` | 字段名、getter/setter |
| `MaterialBatchConverter.java` | getter 调用 |
| `MaterialBatchRepository.java` | 查询方法名（如有） |
| `MaterialReceipt.java` | 方法调用（如有） |
| `MaterialReceiptDto.java` | 字段引用（如有） |
| `MaterialReceiptService.java` | 方法调用 |
| `MaterialBatchService.java` | 方法调用 |
| `MaterialInboundLedger.java` | 方法调用（如有） |
| `MaterialInboundLedgerDto.java` | 字段引用 |
| `MaterialInboundLedgerConverter.java` | getter 调用 |
| `FinancialManager.java` | 方法调用 |
| `InvoiceService.java` | 方法调用 |

### 前端文件（9个）

| 文件 | 修改内容 |
|------|---------|
| `MaterialBatchDto.ts` | 属性名 |
| `MaterialReceiptDto.ts` | 属性名 |
| `MaterialBatchQuery.ts` | 属性名 |
| `MaterialInboundLedgerDto.ts` | 属性名 |
| `GarmentInvoiceCounterpartItemDto.ts` | 属性名 |
| `MaterialReceiptService.ts` | 属性访问 |
| `MaterialBatchMgr.vue` | 属性访问 |
| `MaterialReceiptMgr.vue` | 属性访问 |
| `MaterialReceiptItems.vue` | 属性访问 |

## 实施步骤

### 阶段一：后端 Domain 层

1. **修改 `MaterialBatch.java`**
   - 将 `invoiceStatus` 重命名为 `invoiceProgress`
   - 将 `shipmentStatus` 重命名为 `shipmentProgress`
   - 添加 `@Column` 注解显式指定数据库列名（保持向后兼容）
   - 编译验证

### 阶段二：后端 Application 层

2. **修改 DTO 和 Query**
   - `MaterialBatchDto.java`: 重命名属性
   - `MaterialBatchQuery.java`: 重命名属性
   - `MaterialInboundLedgerDto.java`: 重命名属性
   - 编译验证

3. **修改 Converter**
   - `MaterialBatchConverter.java`: 更新 getter 调用
   - `MaterialInboundLedgerConverter.java`: 更新 getter 调用
   - 编译验证

4. **修改 Service**
   - `MaterialReceiptService.java`: 更新方法调用
   - `MaterialBatchService.java`: 更新方法调用
   - `InvoiceService.java`: 更新方法调用
   - `FinancialManager.java`: 更新方法调用
   - 编译验证

### 阶段三：前端

5. **修改 TypeScript DTO/Query**
   - `MaterialBatchDto.ts`
   - `MaterialReceiptDto.ts`
   - `MaterialBatchQuery.ts`
   - `MaterialInboundLedgerDto.ts`
   - `GarmentInvoiceCounterpartItemDto.ts`

6. **修改 Vue 组件**
   - `MaterialBatchMgr.vue`
   - `MaterialReceiptMgr.vue`
   - `MaterialReceiptItems.vue`
   - `MaterialReceiptEdit.vue`
   - `MaterialReceiptService.ts`
   - 其他引用文件

### 阶段四：验证

7. **后端测试**
   - 运行 `./mvnw test`

8. **前端类型检查**
   - 运行 `npm run typecheck`

## 风险评估

- **低风险**：纯重命名操作，IDE 支持安全重构
- **数据库兼容**：通过显式指定 `@Column(name = "xxx")` 保持列名不变，无需数据库迁移
- **API 兼容**：JSON 序列化字段名会变化，前端需同步更新

## 回滚方案

如有问题，可通过 Git 回滚所有修改。
