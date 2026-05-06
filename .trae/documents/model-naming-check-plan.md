# Model 目录命名规范检查计划（修订版）

## 📊 检查概览

**检查范围**：`/application/model/` 目录  
**总类数**：250个  
- Vo 类：46个
- Dto 类：100个
- Command 类：39个
- Query 类：65个

## 🔍 发现的问题

### 1. 命名不规范问题

#### 1.1 Result 类命名不规范

**问题**：Result 类应该以 Vo 或 Dto 结尾，但当前命名不符合规范

| 后端文件 | 当前命名 | 应该命名 | 前端文件 | 影响范围 |
|---------|---------|---------|---------|---------|
| vo/MarkupProfitRateChangeCheckResult.java | MarkupProfitRateChangeCheckResult | MarkupProfitRateChangeCheckResultVo | 无 | 后端 |
| vo/RecalculateResult.java | RecalculateResult | RecalculateResultVo | 无 | 后端 |
| vo/TaxRateMaintainResult.java | TaxRateMaintainResult | TaxRateMaintainResultVo | 无 | 后端 |
| dto/DingUserImportResult.java | DingUserImportResult | DingUserImportResultDto | dto/DingUserImportResult.ts | 前后端 |
| dto/LoginResult.java | LoginResult | LoginResultDto | dto/LoginResult.ts | 前后端 |
| dto/SasNptsEmlImportResult.java | SasNptsEmlImportResult | SasNptsEmlImportResultDto | dto/SasNptsEmlImportResult.ts | 前后端 |
| dto/SasInvtHeadImportResult.java | SasInvtHeadImportResult | SasInvtHeadImportResultDto | dto/InvtHeadTypeImportResult.ts | 前后端 |

**修复方案**：
- 后端：重命名类文件和类名
- 前端：同步修改对应的 TypeScript 文件
- 全局搜索替换所有引用

---

#### 1.2 Item 和 Entry 使用不一致

**问题**：明细行的命名不统一，有些用 Item，有些用 Entry

| 后端文件 | 当前命名 | 应该命名 | 前端文件 | 影响范围 |
|---------|---------|---------|---------|---------|
| dto/PurchaseOrderEntryDto.java | PurchaseOrderEntryDto | PurchaseOrderItemDto | dto/PurchaseOrderEntryDto.ts | 前后端 |
| vo/PurchaseOrderEntryVo.java | PurchaseOrderEntryVo | PurchaseOrderItemVo | 无 | 后端 |
| dto/LogisticsBillRequestEntryDto.java | LogisticsBillRequestEntryDto | LogisticsBillRequestItemDto | 无 | 后端 |

**修复方案**：
- 后端：重命名类文件和类名
- 前端：同步修改对应的 TypeScript 文件
- 全局搜索替换所有引用

---

#### 1.3 拼写错误

| 后端文件 | 错误命名 | 正确命名 | 前端文件 | 影响范围 |
|---------|---------|---------|---------|---------|
| dto/LogisticsBillRequestItemIDto.java | ItemIDto | ItemDto | 无 | 后端 |

**修复方案**：
- 后端：重命名类文件和类名
- 全局搜索替换所有引用

---

#### 1.4 命名过长

| 后端文件 | 当前命名 | 建议命名 | 前端文件 | 影响范围 |
|---------|---------|---------|---------|---------|
| dto/PurchaseSettlementInvoiceMatchReceiptItemDto.java | PurchaseSettlementInvoiceMatchReceiptItemDto | PurchaseSettlementReceiptMatchItemDto | dto/PurchaseSettlementInvoiceMatchReceiptItemDto.ts | 前后端 |
| dto/InvoiceMatchRequestItemInvoiceUsageDetailDto.java | InvoiceMatchRequestItemInvoiceUsageDetailDto | InvoiceMatchItemUsageDetailDto | 无 | 后端 |

**修复方案**：
- 后端：重命名类文件和类名
- 前端：同步修改对应的 TypeScript 文件
- 全局搜索替换所有引用

---

### 2. Dto 内部类问题 ⚠️ 重要

**问题**：Dto 中存在内部类定义，应该提取为独立的类文件

| 后端文件 | 内部类 | 是否独立存在 | 修复方案 |
|---------|-------|------------|---------|
| dto/SampleOrderDto.java | SampleOrderItemDto | ✅ 已独立存在 | 删除内部类，使用独立类 |
| dto/SampleOrderDto.java | SampleOrderChargeDto | ✅ 已独立存在 | 删除内部类，使用独立类 |
| dto/BulkOrderDto.java | BulkOrderItemDto | ✅ 已独立存在 | 删除内部类，使用独立类 |
| dto/MaterialReceiptDto.java | DeliveryInfo | ❌ 不存在 | 提取为独立类 MaterialReceiptDeliveryInfoDto |
| dto/FinancialCostReportItemDto.java | CompanyShippingCost | ❌ 不存在 | 提取为独立类 CompanyShippingCostDto |
| dto/DingApprovalDetailDto.java | CcUserDto | ✅ 已独立存在 | 删除内部类，使用独立类 |
| dto/DingApprovalDetailDto.java | OperationRecordDto | ✅ 已独立存在 | 删除内部类，使用独立类 |
| dto/DingApprovalDetailDto.java | TaskDto | ✅ 已独立存在 | 删除内部类，使用独立类 |
| dto/VasBomSkuDto.java | ConfiguredMaterial | ❌ 不存在 | 提取为独立类 VasBomConfiguredMaterialDto |

**修复方案**：
1. **已独立存在的内部类**：删除内部类定义，使用已存在的独立类
2. **不存在独立类的内部类**：提取为独立的 Dto 类文件

---

### 3. 前端 Model 层同步问题 ⚠️ 重要

**问题**：后端重命名后，需要同步修改前端的 TypeScript 文件

**前端 Model 目录结构**：
- command/ - 命令对象（39个文件）
- dto/ - 数据传输对象（150+个文件）
- enums/ - 枚举定义（100+个文件）
- query/ - 查询对象（65个文件）

**需要同步修改的前端文件**：

| 后端修改 | 前端文件修改 | 影响范围 |
|---------|------------|---------|
| DingUserImportResult → DingUserImportResultDto | dto/DingUserImportResult.ts → dto/DingUserImportResultDto.ts | 前后端 |
| LoginResult → LoginResultDto | dto/LoginResult.ts → dto/LoginResultDto.ts | 前后端 |
| SasNptsEmlImportResult → SasNptsEmlImportResultDto | dto/SasNptsEmlImportResult.ts → dto/SasNptsEmlImportResultDto.ts | 前后端 |
| SasInvtHeadImportResult → SasInvtHeadImportResultDto | dto/InvtHeadTypeImportResult.ts → dto/SasInvtHeadImportResultDto.ts | 前后端 |
| PurchaseOrderEntryDto → PurchaseOrderItemDto | dto/PurchaseOrderEntryDto.ts → dto/PurchaseOrderItemDto.ts | 前后端 |
| PurchaseSettlementInvoiceMatchReceiptItemDto → PurchaseSettlementReceiptMatchItemDto | dto/PurchaseSettlementInvoiceMatchReceiptItemDto.ts → dto/PurchaseSettlementReceiptMatchItemDto.ts | 前后端 |

**修复方案**：
1. 后端重命名类文件和类名
2. 前端重命名 TypeScript 文件和接口名
3. 全局搜索替换所有引用（前端和后端）

---

## 📋 修复计划

### 阶段1：提取 Dto 内部类（高优先级）

**影响范围**：9个内部类

**执行步骤**：
1. 检查内部类是否已独立存在
2. 如果已存在，删除内部类，使用独立类
3. 如果不存在，提取为独立的 Dto 类文件
4. 修改引用内部类的代码
5. 编译测试

**详细清单**：

#### 1.1 删除已存在的内部类（6个）

| 文件 | 内部类 | 独立类文件 | 操作 |
|------|-------|----------|------|
| SampleOrderDto.java | SampleOrderItemDto | dto/SampleOrderItemDto.java | 删除内部类 |
| SampleOrderDto.java | SampleOrderChargeDto | dto/SampleOrderChargeDto.java | 删除内部类 |
| BulkOrderDto.java | BulkOrderItemDto | dto/BulkOrderItemDto.java | 删除内部类 |
| DingApprovalDetailDto.java | CcUserDto | dto/CcUserDto.java | 删除内部类 |
| DingApprovalDetailDto.java | OperationRecordDto | dto/OperationRecordDto.java | 删除内部类 |
| DingApprovalDetailDto.java | TaskDto | dto/TaskDto.java | 删除内部类 |

#### 1.2 提取不存在的内部类（3个）

| 文件 | 内部类 | 新独立类文件 | 操作 |
|------|-------|-----------|------|
| MaterialReceiptDto.java | DeliveryInfo | dto/MaterialReceiptDeliveryInfoDto.java | 提取为独立类 |
| FinancialCostReportItemDto.java | CompanyShippingCost | dto/CompanyShippingCostDto.java | 提取为独立类 |
| VasBomSkuDto.java | ConfiguredMaterial | dto/VasBomConfiguredMaterialDto.java | 提取为独立类 |

---

### 阶段2：重命名 Result 类（高优先级）

**影响范围**：7个后端文件 + 4个前端文件

**执行步骤**：
1. 后端：重命名类文件和类名
2. 前端：重命名 TypeScript 文件和接口名
3. 全局搜索替换所有引用
4. 编译测试

**详细清单**：

| 序号 | 后端文件 | 后端新文件名 | 前端文件 | 前端新文件名 |
|------|---------|------------|---------|------------|
| 1 | vo/MarkupProfitRateChangeCheckResult.java | vo/MarkupProfitRateChangeCheckResultVo.java | 无 | - |
| 2 | vo/RecalculateResult.java | vo/RecalculateResultVo.java | 无 | - |
| 3 | vo/TaxRateMaintainResult.java | vo/TaxRateMaintainResultVo.java | 无 | - |
| 4 | dto/DingUserImportResult.java | dto/DingUserImportResultDto.java | dto/DingUserImportResult.ts | dto/DingUserImportResultDto.ts |
| 5 | dto/LoginResult.java | dto/LoginResultDto.java | dto/LoginResult.ts | dto/LoginResultDto.ts |
| 6 | dto/SasNptsEmlImportResult.java | dto/SasNptsEmlImportResultDto.java | dto/SasNptsEmlImportResult.ts | dto/SasNptsEmlImportResultDto.ts |
| 7 | dto/SasInvtHeadImportResult.java | dto/SasInvtHeadImportResultDto.java | dto/InvtHeadTypeImportResult.ts | dto/SasInvtHeadImportResultDto.ts |

---

### 阶段3：统一 Item/Entry 命名（中优先级）

**影响范围**：3个后端文件 + 1个前端文件

**执行步骤**：
1. 后端：重命名类文件和类名
2. 前端：重命名 TypeScript 文件和接口名
3. 全局搜索替换所有引用
4. 编译测试

**详细清单**：

| 序号 | 后端文件 | 后端新文件名 | 前端文件 | 前端新文件名 |
|------|---------|------------|---------|------------|
| 1 | dto/PurchaseOrderEntryDto.java | dto/PurchaseOrderItemDto.java | dto/PurchaseOrderEntryDto.ts | dto/PurchaseOrderItemDto.ts |
| 2 | vo/PurchaseOrderEntryVo.java | vo/PurchaseOrderItemVo.java | 无 | - |
| 3 | dto/LogisticsBillRequestEntryDto.java | dto/LogisticsBillRequestItemDto.java | 无 | - |

---

### 阶段4：修复拼写错误（中优先级）

**影响范围**：1个后端文件

**执行步骤**：
1. 后端：重命名类文件和类名
2. 全局搜索替换所有引用
3. 编译测试

**详细清单**：

| 序号 | 后端文件 | 后端新文件名 |
|------|---------|------------|
| 1 | dto/LogisticsBillRequestItemIDto.java | dto/LogisticsBillRequestItemDto.java |

---

### 阶段5：简化过长命名（低优先级）

**影响范围**：2个后端文件 + 1个前端文件

**执行步骤**：
1. 后端：重命名类文件和类名
2. 前端：重命名 TypeScript 文件和接口名
3. 全局搜索替换所有引用
4. 编译测试

**详细清单**：

| 序号 | 后端文件 | 后端新文件名 | 前端文件 | 前端新文件名 |
|------|---------|------------|---------|------------|
| 1 | dto/PurchaseSettlementInvoiceMatchReceiptItemDto.java | dto/PurchaseSettlementReceiptMatchItemDto.java | dto/PurchaseSettlementInvoiceMatchReceiptItemDto.ts | dto/PurchaseSettlementReceiptMatchItemDto.ts |
| 2 | dto/InvoiceMatchRequestItemInvoiceUsageDetailDto.java | dto/InvoiceMatchItemUsageDetailDto.java | 无 | - |

---

## 🎯 命名规范总结

### Model 类命名规范

| 类型 | 后缀 | 用途 | 示例 |
|------|------|------|------|
| **Vo** | Vo | 前端展示的简单值对象 | SupplierVo, CustomerVo |
| **Dto** | Dto | API传输的数据传输对象 | PurchaseOrderDto, InvoiceDto |
| **Command** | Command | 操作命令对象 | SaveCommand, UpdateCommand |
| **Query** | Query | 查询条件对象 | PurchaseOrderQuery, InvoiceQuery |
| **Result** | ResultVo/ResultDto | 操作结果对象 | RecalculateResultVo, LoginResultDto |
| **Item** | Item | 明细行项目 | InvoiceItemDto, PurchaseOrderItemDto |

### 内部类规范

**禁止在 Dto/Vo 中定义内部类**，应该：
1. 提取为独立的 Dto/Vo 类文件
2. 使用组合关系引用

### 前后端同步规范

**后端重命名时，必须同步修改前端**：
1. 后端：重命名 Java 类文件和类名
2. 前端：重命名 TypeScript 文件和接口名
3. 全局搜索替换所有引用（前端和后端）
4. 编译测试通过

---

## 📊 影响评估

### 高风险修改

- **提取 Dto 内部类**：影响范围较大，需要修改多个文件的引用
- **Result 类重命名**：影响前后端，需要同步修改

### 中风险修改

- **Item/Entry 统一**：影响前后端，需要同步修改
- **拼写错误修复**：影响范围较小

### 低风险修改

- **过长命名简化**：影响前后端，可以逐步进行

---

## ✅ 验收标准

1. 所有类命名符合规范
2. 所有内部类已提取为独立类
3. 所有引用已更新（前端和后端）
4. 后端编译测试通过
5. 前端类型检查通过
6. 功能测试通过

---

**计划创建时间**：2026-05-02  
**预计完成时间**：2026-05-04  
**负责人**：开发团队
