# MaterialPurchaseContract → PurchaseOrder 重构计划

## 一、重命名映射表

### 1.1 类型/类名映射

| 原名称 | 新名称 | 类型 | 影响范围 |
|--------|--------|------|----------|
| MaterialPurchaseContract | PurchaseOrder | 实体 | 领域层 |
| MaterialPurchaseContractEntry | PurchaseOrderEntry | 实体 | 领域层 |
| MaterialPurchaseContractFee | PurchaseOrderFee | 实体 | 领域层 |
| MaterialPurchaseContractRepository | PurchaseOrderRepository | Repository | 领域层 |
| MaterialPurchaseContractEntryRepository | PurchaseOrderEntryRepository | Repository | 领域层 |
| MaterialPurchaseContractFeeRepository | PurchaseOrderFeeRepository | Repository | 领域层 |
| MaterialPurchaseContractStatus | PurchaseOrderStatus | 枚举 | 领域层 |
| MaterialPurchaseContractService | PurchaseOrderService | Service | 应用层/前端 |
| MaterialPurchaseContractController | PurchaseOrderController | Controller | 应用层 |
| MaterialPurchaseContractConverter | PurchaseOrderConverter | Converter | 应用层 |
| MaterialPurchaseContractFeeConverter | PurchaseOrderFeeConverter | Converter | 应用层 |
| MaterialPurchaseContractDto | PurchaseOrderDto | DTO | 应用层/前端 |
| MaterialPurchaseContractEntryDto | PurchaseOrderEntryDto | DTO | 应用层/前端 |
| MaterialPurchaseContractFeeDto | PurchaseOrderFeeDto | DTO | 应用层/前端 |
| MaterialPurchaseContractVo | PurchaseOrderVo | VO | 应用层 |
| MaterialPurchaseContractEntryVo | PurchaseOrderEntryVo | VO | 应用层 |
| MaterialPurchaseContractQuery | PurchaseOrderQuery | Query | 应用层/前端 |
| MaterialPurchaseContractAction | PurchaseOrderAction | Action | 应用层 |
| MaterialPurchaseContractActionChecker | PurchaseOrderActionChecker | ActionChecker | 应用层 |
| MaterialPurchaseContractUpdateClauseCommand | PurchaseOrderUpdateClauseCommand | Command | 应用层/前端 |
| MaterialPurchaseContractReviewHandler | PurchaseOrderReviewHandler | ReviewHandler | 应用层 |
| MaterialPurchaseContractGenerator | PurchaseOrderGenerator | Generator | 应用层 |

### 1.2 字段名映射

| 原字段 | 新字段 | 出现位置 | 说明 |
|--------|--------|----------|------|
| `contract` | `order` | MaterialPurchaseSchedule | 领域实体关联 |
| `contract` | `order` | MaterialBatch | 领域实体关联 |
| `contract` | `order` | MaterialReceipt | 领域实体关联 |
| `contract` | `order` | MaterialShipment | 领域实体关联 |
| `contract` | `order` | MaterialPurchaseSettlement | 领域实体关联 |
| `contract` | `order` | PaymentRequest | 领域实体关联 |
| `contract` | `order` | BulkMaterialCost | 领域实体关联 |
| `contract` | `order` | MaterialInboundLedger | 领域实体关联 |
| `contract` | `order` | MaterialIntercompanyLedger | 领域实体关联 |
| `contractId` | `orderId` | 各DTO/VO | 外键字段 |
| `contractNo` | `orderNo` | 各DTO/VO | 编号字段 |

### 1.3 API路径映射

| 原API | 新API | 说明 |
|-------|-------|------|
| `materialPurchaseContract.query` | `purchaseOrder.query` | 列表查询 |
| `materialPurchaseContract.getById` | `purchaseOrder.getById` | ID查询 |
| `materialPurchaseContract.getByNo` | `purchaseOrder.getByNo` | 编号查询 |
| `materialPurchaseContract.save` | `purchaseOrder.save` | 保存 |
| `materialPurchaseContract.delete` | `purchaseOrder.delete` | 删除 |
| `materialPurchaseContract.submit` | `purchaseOrder.submit` | 提交 |
| `materialPurchaseContract.review` | `purchaseOrder.review` | 审核 |
| `materialPurchaseContract.refuse` | `purchaseOrder.refuse` | 拒绝 |
| `materialPurchaseContract.revoke` | `purchaseOrder.revoke` | 撤销 |
| `materialPurchaseContract.updateClause` | `purchaseOrder.updateClause` | 更新条款 |
| `materialPurchaseContract.sign` | `purchaseOrder.sign` | 签约 |
| `materialPurchaseContractFee.*` | `purchaseOrderFee.*` | 费用相关 |

### 1.4 组件引用映射

| 原组件名 | 新组件名 | 说明 |
|----------|----------|------|
| `material-purchase-contract-mgr` | `purchase-order-mgr` | 列表页 |
| `material-purchase-contract-edit` | `purchase-order-edit` | 详情页 |
| `material-purchase-contract-entries` | `purchase-order-entries` | 条目组件 |
| `material-purchase-contract-schedules` | `purchase-order-schedules` | 计划组件 |
| `material-purchase-contract-fees` | `purchase-order-fees` | 费用组件 |
| `material-purchase-contract-file` | `purchase-order-file` | 文件组件 |
| `material-purchase-contract-link` | `purchase-order-link` | 链接组件 |
| `material-purchase-contract-cell` | `purchase-order-cell` | 单元格组件 |
| `material-purchase-contract-select` | `purchase-order-select` | 选择器组件 |
| `material-purchase-contract-select-window` | `purchase-order-select-window` | 选择窗口 |

---

## 二、文件操作清单

### 2.1 后端领域层文件

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | `domain/material/purchase/MaterialPurchaseContract.java` → `PurchaseOrder.java` | 聚合根 |
| 重命名 | `domain/material/purchase/MaterialPurchaseContractEntry.java` → `PurchaseOrderEntry.java` | 实体 |
| 重命名 | `domain/material/purchase/MaterialPurchaseContractFee.java` → `PurchaseOrderFee.java` | 实体 |
| 重命名 | `domain/material/purchase/MaterialPurchaseContractRepository.java` → `PurchaseOrderRepository.java` | Repository |
| 重命名 | `domain/material/purchase/MaterialPurchaseContractEntryRepository.java` → `PurchaseOrderEntryRepository.java` | Repository |
| 重命名 | `domain/material/purchase/MaterialPurchaseContractFeeRepository.java` → `PurchaseOrderFeeRepository.java` | Repository |
| 重命名 | `domain/material/purchase/MaterialPurchaseContractStatus.java` → `PurchaseOrderStatus.java` | 枚举 |
| 修改 | `domain/material/purchase/MaterialPurchaseSchedule.java` | 字段 `contract` → `order` |
| 修改 | `domain/material/receive/MaterialBatch.java` | 字段 `contract` → `order` |
| 修改 | `domain/material/receive/MaterialReceipt.java` | 字段 `contract` → `order` |
| 修改 | `domain/material/shipment/MaterialShipment.java` | 字段 `contract` → `order` |
| 修改 | `domain/financial/settlement/MaterialPurchaseSettlement.java` | 字段 `contract` → `order` |
| 修改 | `domain/financial/payment/PaymentRequest.java` | 字段 `contract` → `order` |
| 修改 | `domain/bulk/cost/BulkMaterialCost.java` | 字段 `contract` → `order` |
| 修改 | `domain/financial/material/MaterialInboundLedger.java` | 字段 `contract` → `order` |
| 修改 | `domain/financial/material/MaterialIntercompanyLedger.java` | 字段 `contract` → `order` |

### 2.2 后端应用层文件

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | `application/controller/MaterialPurchaseContractController.java` → `PurchaseOrderController.java` | Controller |
| 重命名 | `application/service/MaterialPurchaseContractService.java` → `PurchaseOrderService.java` | Service |
| 重命名 | `application/converter/MaterialPurchaseContractConverter.java` → `PurchaseOrderConverter.java` | Converter |
| 重命名 | `application/converter/MaterialPurchaseContractFeeConverter.java` → `PurchaseOrderFeeConverter.java` | Converter |
| 重命名 | `application/model/dto/MaterialPurchaseContractDto.java` → `PurchaseOrderDto.java` | DTO |
| 重命名 | `application/model/dto/MaterialPurchaseContractEntryDto.java` → `PurchaseOrderEntryDto.java` | DTO |
| 重命名 | `application/model/dto/MaterialPurchaseContractFeeDto.java` → `PurchaseOrderFeeDto.java` | DTO |
| 重命名 | `application/model/vo/MaterialPurchaseContractVo.java` → `PurchaseOrderVo.java` | VO |
| 重命名 | `application/model/vo/MaterialPurchaseContractEntryVo.java` → `PurchaseOrderEntryVo.java` | VO |
| 重命名 | `application/model/query/MaterialPurchaseContractQuery.java` → `PurchaseOrderQuery.java` | Query |
| 重命名 | `application/model/command/MaterialPurchaseContractUpdateClauseCommand.java` → `PurchaseOrderUpdateClauseCommand.java` | Command |
| 重命名 | `application/actions/MaterialPurchaseContractAction.java` → `PurchaseOrderAction.java` | Action |
| 重命名 | `application/actions/MaterialPurchaseContractActionChecker.java` → `PurchaseOrderActionChecker.java` | ActionChecker |
| 重命名 | `application/manager/review/MaterialPurchaseContractReviewHandler.java` → `PurchaseOrderReviewHandler.java` | ReviewHandler |
| 重命名 | `application/manager/contract/MaterialPurchaseContractGenerator.java` → `PurchaseOrderGenerator.java` | Generator |
| 修改 | `application/model/dto/MaterialPurchaseScheduleDto.java` | 字段 `contract` → `order` |
| 修改 | `application/model/dto/MaterialReceiptDto.java` | 字段 `contract` → `order` |
| 修改 | `application/model/dto/MaterialBatchDto.java` | 字段 `contract` → `order` |
| 修改 | `application/model/dto/MaterialShipmentDto.java` | 字段 `contract` → `order` |
| 修改 | `application/model/dto/MaterialPurchaseSettlementDto.java` | 字段 `contract` → `order` |
| 修改 | `application/model/dto/PaymentRequestDto.java` | 字段 `contract` → `order` |
| 修改 | `application/model/vo/MaterialPurchaseScheduleVo.java` | 字段 `contractId` → `orderId` |
| 修改 | `application/converter/MaterialPurchaseScheduleConverter.java` | 字段映射更新 |
| 修改 | `application/converter/MaterialReceiptConverter.java` | 字段映射更新 |
| 修改 | `application/converter/MaterialShipmentConverter.java` | 字段映射更新 |
| 修改 | `application/converter/MaterialPurchaseSettlementConverter.java` | 字段映射更新 |
| 修改 | `application/converter/PaymentRequestConverter.java` | 字段映射更新 |
| 修改 | `application/manager/PurchaseManager.java` | 引用更新 |

### 2.3 前端UI层文件

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | `api/materialPurchaseContractApi.ts` → `purchaseOrderApi.ts` | API |
| 重命名 | `api/materialPurchaseContractFeeApi.ts` → `purchaseOrderFeeApi.ts` | API |
| 重命名 | `model/dto/MaterialPurchaseContractDto.ts` → `PurchaseOrderDto.ts` | DTO |
| 重命名 | `model/dto/MaterialPurchaseContractEntryDto.ts` → `PurchaseOrderEntryDto.ts` | DTO |
| 重命名 | `model/dto/MaterialPurchaseContractFeeDto.ts` → `PurchaseOrderFeeDto.ts` | DTO |
| 重命名 | `model/query/MaterialPurchaseContractQuery.ts` → `PurchaseOrderQuery.ts` | Query |
| 重命名 | `model/command/MaterialPurchaseContractUpdateClauseCommand.ts` → `PurchaseOrderUpdateClauseCommand.ts` | Command |
| 重命名 | `view/manager/MaterialPurchaseContractMgr.vue` → `PurchaseOrderMgr.vue` | 列表页 |
| 重命名 | `view/domain/material/MaterialPurchaseContractEdit.vue` → `PurchaseOrderEdit.vue` | 详情页 |
| 重命名 | `view/domain/material/MaterialPurchaseContractEntries.vue` → `PurchaseOrderEntries.vue` | 条目组件 |
| 重命名 | `view/domain/material/MaterialPurchaseContractSchedules.vue` → `PurchaseOrderSchedules.vue` | 计划组件 |
| 重命名 | `view/domain/material/MaterialPurchaseContractFees.vue` → `PurchaseOrderFees.vue` | 费用组件 |
| 重命名 | `view/domain/material/MaterialPurchaseContractFile.vue` → `PurchaseOrderFile.vue` | 文件组件 |
| 重命名 | `view/support/link/MaterialPurchaseContractLink.vue` → `PurchaseOrderLink.vue` | 链接组件 |
| 重命名 | `view/support/cell/MaterialPurchaseContractCell.vue` → `PurchaseOrderCell.vue` | 单元格组件 |
| 重命名 | `view/support/select/MaterialPurchaseContractSelect.vue` → `PurchaseOrderSelect.vue` | 选择器组件 |
| 重命名 | `view/support/select/MaterialPurchaseContractSelectWindow.vue` → `PurchaseOrderSelectWindow.vue` | 选择窗口 |
| 修改 | `view/manager/MaterialReceiptMgr.vue` | 组件引用、字段绑定 |
| 修改 | `view/manager/MaterialPurchaseSettlementMgr.vue` | 组件引用、字段绑定 |
| 修改 | `view/manager/PaymentRequestMgr.vue` | 组件引用、字段绑定 |
| 修改 | `view/domain/material/MaterialReceiptEdit.vue` | 组件引用、字段绑定 |
| 修改 | `view/domain/material/MaterialRequestSchedules.vue` | 组件引用、字段绑定 |
| 修改 | `view/domain/material/MaterialScheduler.vue` | 组件引用、字段绑定 |
| 修改 | `view/domain/settlement/MaterialPurchaseSettlementContractInfo.vue` | 组件引用、字段绑定 |
| 修改 | `view/domain/settlement/MaterialPurchaseSettlementContractFees.vue` | 组件引用、字段绑定 |
| 修改 | `view/domain/settlement/MaterialPurchaseInvoiceNotice.vue` | 组件引用、字段绑定 |
| 修改 | `view/domain/payment/PaymentRequestSettlements.vue` | 组件引用、字段绑定 |
| 修改 | `view/domain/payment/PaymentRequestEdit.vue` | 组件引用、字段绑定 |
| 修改 | `model/dto/MaterialPurchaseScheduleDto.ts` | 字段 `contract` → `order` |
| 修改 | `model/dto/MaterialReceiptDto.ts` | 字段 `contract` → `order` |
| 修改 | `model/dto/MaterialBatchDto.ts` | 字段 `contract` → `order` |
| 修改 | `model/dto/MaterialShipmentDto.ts` | 字段 `contract` → `order` |
| 修改 | `model/dto/MaterialPurchaseSettlementDto.ts` | 字段 `contract` → `order` |
| 修改 | `model/dto/PaymentRequestDto.ts` | 字段 `contract` → `order` |
| 修改 | `dictionary/SysDictionary.ts` | 枚举引用 |
| 修改 | `AppDescriptor.ts` | 路由配置 |

---

## 三、执行策略

### 3.1 后端：全自动执行 ✅

| 维度 | 评估 | 说明 |
|------|------|------|
| 类型安全 | 🟢 强 | Java强类型，编译器捕获所有错误 |
| IDE重构 | 🟢 可靠 | 类名/字段名重构自动更新引用 |
| 验证方式 | 🟢 完善 | 编译 + 单元测试 |
| 整体风险 | 🟢 低 | 可全自动执行 |

### 3.2 前端：保守执行 ⚠️

| 维度 | 评估 | 说明 |
|------|------|------|
| 类型安全 | 🟡 弱 | TypeScript可选，运行时才发现错误 |
| 变量名冲突 | 🟡 中 | `contract` → `order`，可能与其他order混淆 |
| 模板绑定 | 🔴 高 | Vue模板字段绑定容易遗漏 |
| Props一致性 | 🔴 高 | 父子组件传递需手动检查 |
| 整体风险 | 🟡 中 | 需保守执行 |

---

## 四、数据库变更

| 原表名/列名 | 新表名/列名 | SQL |
|-------------|-------------|-----|
| `material_purchase_contract` | `purchase_order` | `ALTER TABLE material_purchase_contract RENAME TO purchase_order;` |
| `material_purchase_contract_entry` | `purchase_order_entry` | `ALTER TABLE material_purchase_contract_entry RENAME TO purchase_order_entry;` |
| `material_purchase_contract_fee` | `purchase_order_fee` | `ALTER TABLE material_purchase_contract_fee RENAME TO purchase_order_fee;` |
| `contract_id` (material_purchase_schedule) | `order_id` | `ALTER TABLE material_purchase_schedule CHANGE contract_id order_id BIGINT;` |
| `contract_id` (material_batch) | `order_id` | `ALTER TABLE material_batch CHANGE contract_id order_id BIGINT;` |
| `contract_id` (material_receipt) | `order_id` | `ALTER TABLE material_receipt CHANGE contract_id order_id BIGINT;` |
| `contract_id` (material_shipment) | `order_id` | `ALTER TABLE material_shipment CHANGE contract_id order_id BIGINT;` |
| `contract_id` (material_purchase_settlement) | `order_id` | `ALTER TABLE material_purchase_settlement CHANGE contract_id order_id BIGINT;` |
| `contract_id` (payment_request) | `order_id` | `ALTER TABLE payment_request CHANGE contract_id order_id BIGINT;` |
| `contract_id` (bulk_material_cost) | `order_id` | `ALTER TABLE bulk_material_cost CHANGE contract_id order_id BIGINT;` |
| `contract_id` (material_inbound_ledger) | `order_id` | `ALTER TABLE material_inbound_ledger CHANGE contract_id order_id BIGINT;` |
| `contract_id` (material_intercompany_ledger) | `order_id` | `ALTER TABLE material_intercompany_ledger CHANGE contract_id order_id BIGINT;` |
| `contract_id` (purchase_order_entry) | `order_id` | `ALTER TABLE purchase_order_entry CHANGE contract_id order_id BIGINT;` |
| `contract_id` (purchase_order_fee) | `order_id` | `ALTER TABLE purchase_order_fee CHANGE contract_id order_id BIGINT;` |

---

## 五、执行步骤

### 阶段一：后端领域层重构（自动）

1. 重命名枚举 `MaterialPurchaseContractStatus` → `PurchaseOrderStatus`
2. 重命名实体 `MaterialPurchaseContract` → `PurchaseOrder`
3. 重命名实体 `MaterialPurchaseContractEntry` → `PurchaseOrderEntry`
4. 重命名实体 `MaterialPurchaseContractFee` → `PurchaseOrderFee`
5. 更新实体中字段 `contract` → `order`
6. 重命名 Repository 文件和接口名
7. 更新 Repository 方法名和 JPQL
8. **编译验证**

### 阶段二：后端应用层重构（自动）

1. 重命名 DTO/VO/Query/Command 文件和类名
2. 更新 DTO 中的字段名
3. 重命名 Converter 文件，更新 MapStruct 映射
4. 重命名 Service 文件，更新方法参数名
5. 重命名 Controller 文件，更新 API 路径
6. 重命名 Action/ActionChecker/ReviewHandler/Generator
7. 更新所有引用类的 import
8. **编译验证 + 测试验证**

### 阶段三：前端文件重命名（自动）

1. 重命名 API/DTO/Query/Command 文件
2. 重命名 Vue 组件文件
3. 更新接口名和类型引用
4. 更新 DTO 字段名
5. **类型检查验证**

### 阶段四：前端变量名修改（手动，逐文件检查）

1. 更新 API 变量名和路径
2. 更新组件 Props 定义
3. 更新模板中的字段绑定
4. 更新 Script 中的变量名
5. 更新路由配置
6. **运行时验证**

---

## 六、验证清单

### 后端验证
- [ ] 领域层编译通过
- [ ] 应用层编译通过
- [ ] 单元测试通过
- [ ] API 路径正确

### 前端验证
- [ ] 类型检查通过
- [ ] 页面加载正常
- [ ] 列表页功能正常
- [ ] 详情页功能正常
- [ ] 保存/提交/审核/签约功能正常
- [ ] 关联页面显示正常

---

## 七、风险控制

### 后端风险控制

| 控制点 | 方式 |
|--------|------|
| 编译错误 | 自动捕获 |
| 类型错误 | 自动捕获 |
| JPQL错误 | 测试验证 |
| 业务逻辑 | 测试验证 |

### 前端风险控制

| 控制点 | 方式 |
|--------|------|
| 类型错误 | typecheck验证 |
| 变量遗漏 | 逐文件检查 |
| Props不一致 | 手动检查 |
| 运行时错误 | 功能测试 |

---

## 八、工程量统计

| 层级 | 文件重命名 | 文件修改 | 总计 |
|------|-----------|----------|------|
| 后端领域层 | 7 | 9 | 16 |
| 后端应用层 | 15 | 12 | 27 |
| 前端UI层 | 17 | 20+ | 37+ |
| **合计** | **39** | **41+** | **80+** |

---

## 九、注意事项

### 9.1 命名一致性原则

| 场景 | 命名规则 | 示例 |
|------|----------|------|
| 领域实体关联字段 | 简短语义名 | `order` ❌ `purchaseOrder` |
| DTO字段（引用其他DTO） | 简短语义名 | `order` ❌ `purchaseOrder` |
| DTO字段（外键ID） | 语义前缀 | `orderId` |
| 组件Props | 简短语义名 | `order` ❌ `purchaseOrder` |

### 9.2 特殊处理

**`contract` 变量名冲突风险**：
- 改为 `order` 后，需注意与其他 `order`（如 BulkOrder、SampleOrder）区分
- 在上下文中通过类型声明区分

### 9.3 API路径冲突

- 原 `materialPurchaseOrder.*` 已改为 `purchaseRequest.*`
- 新 `purchaseOrder.*` 不会冲突
