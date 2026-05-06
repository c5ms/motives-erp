# Model 包全面审查与改进计划

## 一、审查目标

1. **命名规范检查**：确保类名符合分层定位（Command、Dto、Query、Vo）
2. **前后端一致性**：前后台model包结构一一对应
3. **文件组织规范**：前端每个Command单独文件，不写在api中
4. **完整性检查**：确保前后端定义完整对应

## 二、当前结构对比

### 后端 model 包结构

```
application/model/
├── command/     (36个文件)
├── dto/         (145个文件)
├── query/       (63个文件)
└── vo/          (46个文件)
```

### 前端 model 包结构

```
application/model/
├── command/     (23个文件)
├── dto/         (146个文件)
├── enums/       (后端无对应目录，枚举在domain层)
├── query/       (60个文件)
└── vo/          (8个文件)
```

## 三、发现的问题

### 3.1 Command 层问题

**核心问题**：前端部分Command被错误地定义在api文件中，而不是在model/command目录中。

**后端 Controller 使用的 Command（按Controller分组）**：

| Controller | Command | 前端状态 |
|------------|---------|---------|
| MaterialReceiptController | MaterialReceiptSaveCommand | ⚠️ 定义在api文件中 |
| MaterialReceiptController | MaterialBatchAddCommand | ⚠️ 定义在api文件中 |
| MaterialReceiptController | MaterialPrepareBatchAddCommand | ⚠️ 定义在api文件中 |
| MaterialReceiptController | MaterialBatchUpdateCommand | ⚠️ 定义在api文件中 |
| MaterialReceiptController | MaterialReceiptDeliverySaveCommand | ⚠️ 定义在api文件中 |
| PurchaseOrderController | PurchaseOrderUpdateClauseCommand | ⚠️ 命名不一致（前端是MaterialPurchaseContractUpdateClauseCommand） |
| BulkOrderController | BulkOrderSaveCommand | ✅ 在model/command |
| BulkOrderController | BulkOrderChangeStyleCommand | ✅ 在model/command |
| ExchangeRateController | ExchangeRateMaintainCommand | ✅ 在model/command |
| BulkShipmentCostController | BulkShipmentCostSaveCommand | ✅ 在model/command |
| BulkShipmentCostController | BulkShipmentCustomsTaxRateCommand | ❌ 缺失 |
| DeclarationElementController | DeclarationElementSaveCommand | ❌ 缺失 |
| StockTransferOrderController | StockTransferOrderConfirmCommand | ✅ 在model/command |
| MaterialInvoiceCounterpartRegisterController | MaterialInvoiceCounterpartRegisterCommand | ✅ 在model/command |
| DeliveryBookingController | DeliveryBookingCreateCommand | ✅ 在model/command |
| DeliveryBookingController | DeclarationElementUpdateCommand | ❌ 缺失 |
| BulkBudgetController | BudgetSaveCommand | ✅ 在model/command |
| BizDictController | BizDictBatchImportCommand | ✅ 在model/command |
| InvoiceMatchRequestController | InvoiceMatchRequestBatchAllocateCommand | ✅ 在model/command |
| InvoiceMatchRequestController | InvoiceMatchRequestInvoiceIdsCommand | ❌ 缺失 |
| InvoiceMatchRequestController | InvoiceMatchRequestItemsCommand | ❌ 缺失 |
| InvoiceMatchRequestController | InvoiceMatchRequestInvoiceReceiptAllocationCommand | ❌ 缺失 |
| DeliveryBookingSettlementController | AddCustomFeeCommand | ❌ 缺失 |
| SampleProductionScheduleController | SampleProductionScheduleCommand | ✅ 在model/command |
| DingApprovalController | DingApprovalCommentCommand | ✅ 在model/command |
| DingApprovalController | DingApprovalExecuteCommand | ✅ 在model/command |
| DingApprovalController | DingApprovalForwardCommand | ✅ 在model/command |
| ProductionScheduleController | UpdateScheduleProductionInfoCommand | ⚠️ 定义在api文件中 |
| ProductionMaterialReturnController | CreateProductionMaterialReturnCommand | ✅ 在model/command |
| MonthlyTaxRateController | TaxRateMaintainCommand | ❌ 缺失 |
| ProductionContractController | ProductionContractUpdateClauseCommand | ✅ 在model/command |
| GarmentInvoiceCounterpartController | GarmentInvoiceCounterpartItemSaveCommand | ✅ 在model/command |
| VasBomController | VasBomAddItemCommand | ❌ 缺失 |
| VasBomController | VasBomUpdateItemCommand | ❌ 缺失 |
| VasBomController | VasBomRemoveItemCommand | ❌ 缺失 |
| VasBomController | VasBomClearSkuCommand | ❌ 缺失 |

**Command层问题汇总**：

| 问题类型 | 数量 | 说明 |
|---------|------|------|
| 定义在api文件中 | 6个 | 应移动到model/command目录 |
| 缺失 | 12个 | 前端未定义 |
| 命名不一致 | 1个 | MaterialPurchaseContractUpdateClauseCommand → PurchaseOrderUpdateClauseCommand |
| 多余 | 3个 | DingApprovalRevokeCommand, DingApprovalSaveCommand, DingApprovalResult |

**定义在api文件中的Command（需移动）**：
1. `materialReceiptApi.ts`: MaterialReceiptSaveCommand, MaterialBatchAddCommand, MaterialPrepareBatchAddCommand, MaterialBatchUpdateCommand, MaterialReceiptDeliverySaveCommand
2. `productionScheduleApi.ts`: UpdateScheduleProductionInfoCommand

### 3.2 DTO 层问题

| 问题类型 | 后端文件 | 前端状态 | 说明 |
|---------|---------|---------|------|
| 缺失 | AuthedUserDto.java | ❌ 缺失 | 前端未定义 |
| 缺失 | AvailableShipmentDto.java | ✅ 存在 | - |
| 缺失 | BizDictDto.java | ✅ 存在 | - |
| ... | ... | ... | 需要逐个对比 |
| 多余 | BulkOrderItemDto.ts | 后端无 | 前端多余（后端用BulkOrderItemVo） |
| 多余 | CcUserDto.ts | 后端无 | 前端多余 |
| 多余 | InvtHeadTypeImportResult.ts | 后端无 | 前端多余（后端是SasInvtHeadImportResult） |
| 多余 | OperationRecordDto.ts | 后端无 | 前端多余 |
| 多余 | ProductionSettlementNoticeDto.ts | 后端无 | 前端多余 |
| 多余 | SampleOrderChargeDto.ts | 后端无 | 前端多余 |
| 多余 | SampleOrderItemDto.ts | 后端无 | 前端多余 |
| 多余 | TaskDto.ts | 后端无 | 前端多余 |
| 命名 | BulkShipmentVo.ts | - | 应该在vo目录而非dto目录 |

### 3.3 Query 层问题

| 问题类型 | 后端文件 | 前端状态 | 说明 |
|---------|---------|---------|------|
| 缺失 | AvailableShipmentQuery.java | ❌ 缺失 | 前端未定义 |
| 缺失 | PurchaseSettlementPickReceiptItemQuery.java | ❌ 缺失 | 前端未定义 |
| 缺失 | SasInvtHeadQuery.java | ❌ 缺失 | 前端未定义 |
| 缺失 | SasNptsEmlQuery.java | ❌ 缺失 | 前端未定义 |
| 多余 | SampleOrderDeliveryQuery.ts | 后端无 | 前端多余 |
| 多余 | SampleProductionReportQuery.ts | 后端无 | 前端多余 |

### 3.4 Vo 层问题

**核心问题**：前端不应该有独立的vo目录，Vo应该被合并到Dto中。

**当前前端vo目录**：
```
BulkOrderVo.ts
CompanyVo.ts
CustomerVo.ts
FactoryVo.ts
MaterialVo.ts
StyleVo.ts
SupplierVo.ts
```

**问题分析**：
1. 前端vo目录中的文件被多个Dto文件引用
2. 部分Vo文件被错误地放在dto目录中（如BulkShipmentVo.ts、MaterialReceiptVo.ts）
3. 部分Vo被内联定义在Dto文件中（如PurchaseOrderVo、ProductionScheduleVo在MaterialInboundLedgerDto.ts中）

**Vo层改进策略**：
1. **删除前端vo目录**，将所有Vo合并到对应的Dto文件中
2. 将错误放置在dto目录中的Vo文件内容合并到对应的Dto文件
3. 将内联定义的Vo合并到对应的Dto文件
4. 更新所有引用

**需要处理的Vo**：

| 当前位置 | 处理方式 |
|---------|---------|
| vo/BulkOrderVo.ts | 合并到dto/BulkOrderDto.ts |
| vo/CompanyVo.ts | 合并到dto/CompanyDto.ts |
| vo/CustomerVo.ts | 合并到dto/CustomerDto.ts |
| vo/FactoryVo.ts | 合并到dto/FactoryDto.ts |
| vo/MaterialVo.ts | 合并到dto/MaterialDto.ts |
| vo/StyleVo.ts | 合并到dto/StyleDto.ts |
| vo/SupplierVo.ts | 合并到dto/SupplierDto.ts |
| dto/BulkShipmentVo.ts | 合并到dto/BulkShipmentDto.ts |
| dto/MaterialReceiptVo.ts | 合并到dto/MaterialReceiptDto.ts |
| MaterialInboundLedgerDto.ts中的PurchaseOrderVo | 合并到dto/PurchaseOrderDto.ts |
| MaterialInboundLedgerDto.ts中的ProductionScheduleVo | 合并到dto/ProductionScheduleDto.ts |

### 3.5 Enums 层问题

前端有独立的enums目录（约100个枚举文件），后端枚举定义在domain层。

**问题**：前端枚举应该与后端枚举保持一致，但目前：
1. 部分枚举命名不一致
2. 部分枚举前端缺失
3. 部分枚举前端多余

## 四、改进方案

### 4.1 Command 层改进

#### 需要新增的前端Command（18个）

1. AddCustomFeeCommand.ts
2. BulkShipmentCustomsTaxRateCommand.ts
3. DeclarationElementSaveCommand.ts
4. DeclarationElementUpdateCommand.ts
5. InvoiceMatchRequestInvoiceIdsCommand.ts
6. InvoiceMatchRequestInvoiceReceiptAllocationCommand.ts
7. InvoiceMatchRequestItemsCommand.ts
8. MaterialBatchAddCommand.ts
9. MaterialBatchUpdateCommand.ts
10. MaterialPrepareBatchAddCommand.ts
11. MaterialReceiptDeliverySaveCommand.ts
12. MaterialReceiptSaveCommand.ts
13. PurchaseOrderUpdateClauseCommand.ts（重命名MaterialPurchaseContractUpdateClauseCommand.ts）
14. SplitScheduleCommand.ts
15. TaxRateMaintainCommand.ts
16. VasBomAddItemCommand.ts
17. VasBomClearSkuCommand.ts
18. VasBomRemoveItemCommand.ts
19. VasBomUpdateItemCommand.ts

#### 需要删除或移动的前端Command（3个）

1. DingApprovalRevokeCommand.ts → 删除或确认是否后端需要
2. DingApprovalResult.ts → 移动到dto目录
3. DingApprovalSaveCommand.ts → 删除或确认是否后端需要

### 4.2 DTO 层改进

#### 需要新增的前端Dto

1. AuthedUserDto.ts
2. ...（需要详细对比后确定）

#### 需要删除的前端Dto

1. BulkOrderItemDto.ts（后端使用BulkOrderItemVo）
2. CcUserDto.ts
3. InvtHeadTypeImportResult.ts（应重命名为SasInvtHeadImportResult）
4. OperationRecordDto.ts
5. ProductionSettlementNoticeDto.ts
6. SampleOrderChargeDto.ts
7. SampleOrderItemDto.ts
8. TaskDto.ts

#### 需要移动的文件

1. BulkShipmentVo.ts → 从dto目录移动到vo目录

### 4.3 Query 层改进

#### 需要新增的前端Query

1. AvailableShipmentQuery.ts
2. PurchaseSettlementPickReceiptItemQuery.ts
3. SasInvtHeadQuery.ts
4. SasNptsEmlQuery.ts

#### 需要删除的前端Query

1. SampleOrderDeliveryQuery.ts
2. SampleProductionReportQuery.ts

### 4.4 Vo 层改进

#### 需要新增的前端Vo（约38个）

从后端vo目录同步所有Vo定义到前端。

## 五、实施步骤

### 阶段一：Command层规范化（优先级：高）

#### 步骤1.1：移动api文件中的Command到model/command目录
从 `materialReceiptApi.ts` 移动：
1. 创建 `model/command/MaterialReceiptSaveCommand.ts`
2. 创建 `model/command/MaterialBatchAddCommand.ts`
3. 创建 `model/command/MaterialPrepareBatchAddCommand.ts`
4. 创建 `model/command/MaterialBatchUpdateCommand.ts`
5. 创建 `model/command/MaterialReceiptDeliverySaveCommand.ts`
6. 更新 `materialReceiptApi.ts` 的import

从 `productionScheduleApi.ts` 移动：
1. 创建 `model/command/UpdateScheduleProductionInfoCommand.ts`
2. 更新 `productionScheduleApi.ts` 的import

#### 步骤1.2：重命名不一致的Command
- 重命名 `MaterialPurchaseContractUpdateClauseCommand.ts` → `PurchaseOrderUpdateClauseCommand.ts`
- 更新所有引用

#### 步骤1.3：新增缺失的Command（12个）
1. AddCustomFeeCommand.ts
2. BulkShipmentCustomsTaxRateCommand.ts
3. DeclarationElementSaveCommand.ts
4. DeclarationElementUpdateCommand.ts
5. InvoiceMatchRequestInvoiceIdsCommand.ts
6. InvoiceMatchRequestItemsCommand.ts
7. InvoiceMatchRequestInvoiceReceiptAllocationCommand.ts
8. TaxRateMaintainCommand.ts
9. VasBomAddItemCommand.ts
10. VasBomUpdateItemCommand.ts
11. VasBomRemoveItemCommand.ts
12. VasBomClearSkuCommand.ts

#### 步骤1.4：处理多余的Command
- 删除 `DingApprovalRevokeCommand.ts`（后端无对应）
- 删除 `DingApprovalSaveCommand.ts`（后端无对应）
- 移动 `DingApprovalResult.ts` 到 dto 目录

### 阶段二：Vo层合并到Dto（优先级：高）

#### 步骤2.1：合并vo目录中的Vo到对应Dto
1. 合并 `vo/BulkOrderVo.ts` → `dto/BulkOrderDto.ts`
2. 合并 `vo/CompanyVo.ts` → `dto/CompanyDto.ts`
3. 合并 `vo/CustomerVo.ts` → `dto/CustomerDto.ts`
4. 合并 `vo/FactoryVo.ts` → `dto/FactoryDto.ts`
5. 合并 `vo/MaterialVo.ts` → `dto/MaterialDto.ts`
6. 合并 `vo/StyleVo.ts` → `dto/StyleDto.ts`
7. 合并 `vo/SupplierVo.ts` → `dto/SupplierDto.ts`

#### 步骤2.2：合并dto目录中的Vo文件
1. 合并 `dto/BulkShipmentVo.ts` → `dto/BulkShipmentDto.ts`
2. 合并 `dto/MaterialReceiptVo.ts` → `dto/MaterialReceiptDto.ts`

#### 步骤2.3：合并内联定义的Vo
1. 从 `MaterialInboundLedgerDto.ts` 提取 `PurchaseOrderVo` → 合并到 `dto/PurchaseOrderDto.ts`
2. 从 `MaterialInboundLedgerDto.ts` 提取 `ProductionScheduleVo` → 合并到 `dto/ProductionScheduleDto.ts`

#### 步骤2.4：更新所有引用
- 更新所有import路径
- 删除vo目录

### 阶段三：DTO层同步（优先级：中）

#### 步骤3.1：删除多余的Dto
- 删除 `BulkOrderItemDto.ts`（后端使用BulkOrderItemVo）
- 删除 `CcUserDto.ts`
- 删除 `OperationRecordDto.ts`
- 删除 `ProductionSettlementNoticeDto.ts`
- 删除 `SampleOrderChargeDto.ts`
- 删除 `SampleOrderItemDto.ts`
- 删除 `TaskDto.ts`

#### 步骤3.2：重命名不一致的Dto
- 重命名 `InvtHeadTypeImportResult.ts` → `SasInvtHeadImportResult.ts`

### 阶段四：Query层同步（优先级：中）

#### 步骤4.1：新增缺失的Query
1. AvailableShipmentQuery.ts
2. PurchaseSettlementPickReceiptItemQuery.ts
3. SasInvtHeadQuery.ts
4. SasNptsEmlQuery.ts

#### 步骤4.2：删除多余的Query
1. SampleOrderDeliveryQuery.ts
2. SampleProductionReportQuery.ts

### 阶段五：验证与测试

#### 步骤5.1：编译验证
- 后端：`./mvnw compile`
- 前端：`npm run typecheck`

#### 步骤5.2：功能验证
- 确保所有API调用正常
- 确保前端页面正常显示

## 六、验收标准

1. ✅ 前后端model包文件一一对应
2. ✅ 所有类名符合分层规范（Command、Dto、Query、Vo）
3. ✅ 前端每个Command单独文件
4. ✅ 文件目录结构一致
5. ✅ 编译和类型检查通过
