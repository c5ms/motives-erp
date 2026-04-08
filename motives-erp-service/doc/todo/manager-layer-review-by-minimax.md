# Manager 层划分评审报告

**分析工具**：minimax
**分析时间**：2026-04-07
**评审范围**：`com.motiveschina.erp.application.service.manager` 包下全部 14 个类/接口

---

## 评审摘要

- 符合度：6/10
- 问题：P0×1 | P1×4 | P2×2

---

## 问题列表

| 位置 | 级别 | 来源角色 | 维度 | 质疑点 | 需要的证据/解释 | 结论 | 建议 |
|------|------|----------|------|--------|------------------|------|------|
| StockManager | P0 | Architect | 结构 | 职责过重（8种不同业务场景），违反单一职责原则 | 无 | 问题成立 | 拆分为独立的 Manager |
| MaterialCalculator | P1 | Architect | 命名 | 名称无法体现其核心价值——"需求计算" | 无 | 问题成立 | 重命名为 MaterialDemandCalculator |
| InvoiceManager + LedgerManager | P1 | Architect | 结构 | 职责边界模糊，InvoiceManager 计算剩余金额，LedgerManager 同步发票信息，两者存在隐含协作关系但无显式分层 | 无 | 问题成立 | 考虑合并或明确分层 |
| ApprovalHandler/ApprovalManager | P1 | Architect | 命名 | Handler 为接口、Manager 为实现，命名风格不一致易造成误解 | 无 | 问题成立 | 统一命名风格 |
| BulkShipmentValidator | P2 | Architect | 结构 | validate 方法为空实现，类存在但未被真正使用 | 无 | 问题成立 | 补充实现或移除废弃类 |
| PaymentRequestManager | P2 | Architect | 结构 | 职责过小，仅 4 个方法，与 SettlementManager 职责存在重叠 | 无 | 问题成立 | 考虑合并到结算域 |

---

## 详细分析

### 一、各 Manager 职责概览

| Manager | 核心职责 | 涉及领域 |
|---------|----------|----------|
| ApprovalManager | 钉钉审批流程（发起、刷新、同步审批结果） | 审批域 |
| ApprovalHandler | 审批处理接口（启动审批、审批结果回调） | 审批域 |
| BulkShipmentValidator | 大货发货前物料齐料校验 | 生产域 |
| CustomsManager | 报关单与发货单关联管理 | 报关域 |
| DevelopManager | 打样排产生成、生产数同步 | 打样域 |
| InvoiceManager | 发票剩余金额计算、收货明细发票状态刷新 | 财务域 |
| LedgerManager | 物料台账创建/撤销、发票信息同步 | 财务域 |
| MaterialCalculator | 采购需求计算、生产需求计算、物料解析 | 物料域（核心计算器） |
| PaymentRequestManager | 付款单关联结算单汇总金额、确认/撤销/分离结算 | 财务域 |
| ProductionManager | 排产生命周期、生产报告、发货状态同步、调厂 | 生产域 |
| PurchaseManager | 采购合同生效/撤销、采购计划绑定、需求状态同步 | 采购域 |
| SasManager | 加贸手册与核注清单的用量（进/出口、消耗、理论剩余）计算 | 加贸域 |
| ShipmentCostManager | 发货成本计算（FIFO）、成本生效/撤销 | 成本域 |
| StockManager | 采购物料收货确认、库存调拨、盘点、余料处理、样衣签收/使用 | 库存域 |

---

### 二、P0 问题：StockManager 职责过重

**质疑点**：StockManager 承担了 8 种完全不同业务场景的库存操作，违反单一职责原则（SRP）。

**当前包含的场景**：
1. 采购物料收货确认（confirmMaterialPurchaseReceipt）
2. 采购物料收货取消（cancelMaterialPurchaseReceipt）
3. 库存调拨确认（confirmStockTransferOrder）
4. 库存调拨取消（cancelStockTransferOrder）
5. 库存盘点（collateInventory）
6. 生产退料处理（processProductionReturn）
7. 生产退料撤销（revokeProductionReturn）
8. 样衣签收确认（confirmSampleReceipt）
9. 样衣签收取消（cancelSampleReceipt）
10. 样衣使用确认（confirmSampleUsage）

**风险**：
- 单个类超过 400 行，难以维护
- 不同业务场景的变更都可能修改此类
- 无法针对单一业务场景进行独立测试
- 违反"跨层任务"中关于分包应贴近业务域的原则

**建议拆分方案**：

| 新 Manager | 职责 | 归属业务域 |
|------------|------|-----------|
| MaterialReceiptManager | 采购物料收货确认/取消 | 物料域 |
| StockTransferManager | 库存调拨确认/取消 | 库存域 |
| StockCollateManager | 库存盘点 | 库存域 |
| ProductionReturnManager | 生产退料处理/撤销 | 生产域 |
| SampleGarmentManager | 样衣签收/使用 | 打样域 |

**注意**：拆分后需注意事务边界，确保跨 Manager 的操作仍能保证一致性。

---

### 三、P1 问题

#### 3.1 MaterialCalculator 命名不准确

**问题**：`Calculator` 无法体现其核心价值是"需求计算"，容易与价格计算、数量计算混淆。

**建议**：重命名为 `MaterialDemandCalculator`，或 `DemandCalculationManager`。

#### 3.2 InvoiceManager 与 LedgerManager 边界模糊

**质疑点**：
- `InvoiceManager.calculateInvoiceSurplusAmount` 计算发票剩余金额
- `LedgerManager.syncInvoiceInfoFromMatch` 同步发票信息到台账
- 两者都操作 `InvoiceReceiptUsageDetail`，存在隐含协作

**建议**：考虑将发票相关操作统一到 `InvoiceManager`，或明确定义两者职责分层——InvoiceManager 负责发票自身的状态计算，LedgerManager 负责台账层的关联同步。

#### 3.3 ApprovalHandler/ApprovalManager 命名风格不一致

**问题**：
- `ApprovalHandler` 是接口
- `ApprovalManager` 是实现类

这种命名方式容易让人误解 Handler 是一个独立的组件而非接口。

**建议**：统一为 `ApprovalManager`（接口）和 `DingApprovalManager`（实现），或 `ApprovalProcessor`（接口）和 `ApprovalManager`（实现）。

---

### 四、P2 问题

#### 4.1 BulkShipmentValidator 为空实现

**问题**：BulkShipmentValidator 类存在，但其 `validate(ProductionSchedule schedule)` 方法体为空，私有方法 `validateMaterialReady` 和 `validateMaterialSettled` 未被调用。

**建议**：补充实现或移除废弃代码。

#### 4.2 PaymentRequestManager 职责过小

**问题**：PaymentRequestManager 仅 4 个方法，与结算域的 `MaterialPurchaseSettlement` / `ProductionSettlement` 存在紧密耦合。

**建议**：考虑将 PaymentRequestManager 合并到结算相关模块，或与 `SettlementManager`（如果存在）整合。

---

### 五、正交性评估

| Manager 对 | 正交性评估 |
|------------|------------|
| InvoiceManager ↔ LedgerManager | 部分正交，但存在隐含协作 |
| MaterialCalculator ↔ PurchaseManager | 正交，Calculator 负责计算，PurchaseManager 负责协调 |
| ProductionManager ↔ ShipmentCostManager | 正交，ProductionManager 负责生产协调，ShipmentCostManager 负责成本计算 |
| StockManager ↔ LedgerManager | 正交，StockManager 负责库存交易记录，LedgerManager 负责物料台账 |
| ProductionManager ↔ BulkShipmentValidator | 正交性差，存在重复的物料齐料校验逻辑 |

---

### 六、架构建议

#### 建议一：按业务域重组 Manager 包

当前所有 Manager 放在单一 `manager` 包下，建议按业务域拆分：

```
com.motiveschina.erp.application.service.manager
├── approval/        # ApprovalManager, ApprovalHandler
├── customs/          # CustomsManager, SasManager
├── financial/       # InvoiceManager, LedgerManager, PaymentRequestManager
├── inventory/       # StockManager（拆分后）
├── material/        # MaterialCalculator, PurchaseManager
├── production/      # ProductionManager, BulkShipmentValidator, DevelopManager
└── cost/            # ShipmentCostManager
```

#### 建议二：明确 Manager 与 Service 的边界

当前项目中 Manager 和 Service 并存。根据代码分析：
- **Manager**：承担跨域协调、复杂计算、状态同步等职责
- **Service**：承担领域实体的直接管理（CRUD、领域逻辑）

建议在 `backend-development` SKILL.md 中明确两者的使用场景和分层规范。

#### 建议三：建立 Manager 间协作规范

当前 Manager 之间存在隐含协作（如 InvoiceManager 计算 → LedgerManager 同步），建议：
- 通过领域事件（Domain Event）解耦
- 或明确定义 Manager 间的调用链，确保单向依赖

---

## 总结

当前 Manager 层整体结构合理，职责划分基本符合业务域划分，但存在以下核心问题：

1. **P0**：StockManager 职责过重，必须拆分
2. **P1**：MaterialCalculator 命名需优化、InvoiceManager/LedgerManager 边界需明确、ApprovalHandler/ApprovalManager 命名需统一
3. **P2**：BulkShipmentValidator 空实现需处理、PaymentRequestManager 考虑合并

建议优先解决 P0 问题（StockManager 拆分），然后逐步优化 P1 问题，最后处理 P2 问题。

---

*本报告由 minimax 代码分析工具生成*
