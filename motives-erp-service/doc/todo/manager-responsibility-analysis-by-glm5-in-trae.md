# Manager 层职责正交性分析报告

**分析工具**：GLM5 in Trae
**分析时间**：2026-04-07
**评审范围**：`com.motiveschina.erp.application.service.manager` 包下全部 14 个类/接口

---

## 评审摘要

- 符合度：5.5/10
- 问题：P0×2 | P1×5 | P2×3

---

## 问题列表

| 位置 | 级别 | 来源角色 | 维度 | 质疑点 | 需要的证据/解释 | 结论 | 建议 |
|------|------|----------|------|--------|------------------|------|------|
| StockManager | P0 | Architect | 结构 | 职责过重，覆盖 10+ 种不同业务场景，违反 SRP | 无 | 问题成立 | 按业务域拆分 |
| MaterialCalculator | P0 | Architect | 结构 | 体量过大（近 500 行），职责混杂：需求计算 + 物料解析 + 消耗量计算 | 无 | 问题成立 | 拆分为独立计算器 |
| InvoiceManager + LedgerManager | P1 | Architect | 边界 | 发票与台账的派生数据维护分散在两个 Manager，存在隐含协作但无统一入口 | 无 | 问题成立 | 合并或明确分层 |
| ShipmentCostManager | P1 | Architect | 边界 | 同时承担"成本计算"和"台账交易落账"两种职责，边界模糊 | 无 | 问题成立 | 拆分为计算器和落账器 |
| ProductionManager | P1 | Architect | 结构 | 职责跨度大：排产创建 + 报产同步 + 发货状态 + 合同绑定 + 调厂 + 核料流程 | 无 | 问题成立 | 按生命周期拆分 |
| ApprovalHandler/ApprovalManager | P1 | Architect | 命名 | Handler 是接口、Manager 是实现，命名风格不一致 | 无 | 问题成立 | 统一命名风格 |
| BulkShipmentValidator | P2 | Architect | 结构 | validate() 方法为空实现，类存在但未被真正使用 | 无 | 问题成立 | 补充实现或移除 |
| PaymentRequestManager | P2 | Architect | 结构 | 职责过小（4 个方法），与结算域存在重叠 | 无 | 问题成立 | 考虑合并到结算域 |
| CustomsManager | P2 | Architect | 结构 | 职责过小（2 个方法），仅为字段联动更新 | 无 | 问题成立 | 考虑内联到调用方 |

---

## 一、Manager 层现状分析

### 1.1 类清单与职责概览

| Manager | 核心职责 | 代码行数 | 涉及领域 |
|---------|----------|----------|----------|
| ApprovalHandler | 审批处理接口 | 14 | 审批域 |
| ApprovalManager | 钉钉审批流程（发起、刷新、同步） | 148 | 审批域 |
| BulkShipmentValidator | 大货发货前物料齐料校验 | 71 | 生产域 |
| CustomsManager | 报关单与发货单关联管理 | 32 | 报关域 |
| DevelopManager | 打样排产生成、生产数同步 | 69 | 打样域 |
| InvoiceManager | 发票剩余金额计算、收货明细发票状态刷新 | 179 | 财务域 |
| LedgerManager | 物料台账创建/撤销、发票信息同步 | 126 | 财务域 |
| MaterialCalculator | 采购需求计算、生产需求计算、物料解析、消耗量计算 | 499 | 物料域 |
| PaymentRequestManager | 付款单关联结算单汇总金额、确认/撤销/分离结算 | 89 | 财务域 |
| ProductionManager | 排产生命周期、生产报告、发货状态同步、调厂、核料流程 | 368 | 生产域 |
| PurchaseManager | 采购合同生效/撤销、采购计划绑定、需求状态同步 | 336 | 采购域 |
| SasManager | 加贸手册与核注清单的用量计算 | 154 | 加贸域 |
| ShipmentCostManager | 发货成本计算（FIFO）、成本生效/撤销 | 187 | 成本域 |
| StockManager | 采购物料收货确认、库存调拨、盘点、余料处理、样衣签收/使用 | 399 | 库存域 |

### 1.2 Manager 角色分类

从代码形态上看，这些类并非同一层级的概念：

| 角色类型 | Manager | 特征 |
|----------|---------|------|
| **应用编排/跨聚合事务协调** | ProductionManager, PurchaseManager, StockManager | 编排事务、跨聚合联动、生命周期管理 |
| **计算器/纯计算** | MaterialCalculator | 纯计算逻辑，无副作用 |
| **半计算半落账** | ShipmentCostManager | 计算后直接落账 |
| **派生数据维护** | PaymentRequestManager, InvoiceManager, LedgerManager | 维护派生字段、状态同步 |
| **外部集成与回调分发** | ApprovalManager, ApprovalHandler | 外部系统适配 + 回调分发 |
| **轻量联动更新** | CustomsManager | 字段联动更新 |
| **规则校验** | BulkShipmentValidator | 业务规则校验 |
| **领域算法复用** | SasManager | 跨服务复用的领域算法 |

---

## 二、职责正交性分析

### 2.1 结论：职责不完全正交

主要问题：

1. **同名后缀（Manager）下混合了多种角色**
   - 有的像 Application Service（编排事务），有的像 Domain Service（计算/规则），有的只是 Projection/派生字段维护
   - 调用方难以预期 Manager 的抽象承诺

2. **跨边界的派生数据维护被分散在多个 Manager**
   - 发票相关：InvoiceManager + LedgerManager
   - 成本相关：ShipmentCostManager 直接操作台账交易
   - 这些能力都在"财务/成本/台账"相近语义域中，但目前分散为多个入口

3. **存在明显的"单类跨度过大"**
   - StockManager：10+ 种业务场景
   - MaterialCalculator：4 种计算职责
   - ProductionManager：6 种生命周期阶段

### 2.2 具体问题分析

#### P0-1：StockManager 职责过重

**当前包含的场景**：
1. 采购物料收货确认/取消
2. 库存调拨确认/取消
3. 单笔调拨确认/取消
4. 库存盘点
5. 生产退料处理/撤销
6. 样衣签收确认/取消
7. 样衣使用确认/取消
8. 样衣交付确认/取消

**风险**：
- 单个类接近 400 行，难以维护
- 不同业务场景的变更都可能修改此类
- 无法针对单一业务场景进行独立测试
- 违反"分包应贴近业务域"的原则

**建议拆分方案**：

| 新 Manager | 职责 | 归属业务域 |
|------------|------|-----------|
| MaterialReceiptStockManager | 采购物料收货确认/取消 | 物料域 |
| StockTransferManager | 库存调拨确认/取消 | 库存域 |
| StockCollateManager | 库存盘点 | 库存域 |
| ProductionReturnStockManager | 生产退料处理/撤销 | 生产域 |
| SampleGarmentStockManager | 样衣签收/使用/交付 | 打样域 |

#### P0-2：MaterialCalculator 职责混杂

**当前包含的职责**：
1. 采购需求计算（基于大货订单）
2. 采购需求计算（基于物料采购订单）
3. 生产需求计算（基于排产）
4. 物料解析（SKU 模式 / 固定模式）
5. 物料消耗量计算（给 ShipmentCostManager 用）
6. 核料理论消耗计算（给 ProductionManager 用）

**问题**：
- 名称 `Calculator` 无法体现其核心价值是"需求计算"
- 体量接近 500 行，是最大的 Manager
- 职责混杂：需求计算 + 物料解析 + 消耗量计算

**建议拆分方案**：

| 新类名 | 职责 |
|--------|------|
| MaterialDemandCalculator | 采购需求计算、生产需求计算 |
| MaterialResolver | 物料解析（SKU 模式 / 固定模式） |
| MaterialConsumptionCalculator | 物料消耗量计算、核料理论消耗计算 |

#### P1-1：InvoiceManager 与 LedgerManager 边界模糊

**当前职责分布**：

| Manager | 方法 | 职责 |
|---------|------|------|
| InvoiceManager | calculateInvoiceSurplusAmount | 计算发票剩余金额 |
| InvoiceManager | refreshSurplusAmountByInvoiceIds | 刷新发票剩余金额 |
| InvoiceManager | calculateReceiptInvoicedAmount | 计算收货明细发票匹配金额 |
| LedgerManager | createLedgersForSettlement | 创建结算台账 |
| LedgerManager | deleteLedgersForSettlement | 删除结算台账 |
| LedgerManager | syncInvoiceInfoFromMatch | 同步发票信息到台账 |
| LedgerManager | clearInvoiceInfo | 清空台账发票信息 |

**问题**：
- 发票与台账的派生数据维护分散在两个 Manager
- 存在隐含协作关系但无统一入口
- 调用方需要知道"发票数据变化时要同时调用两个 Manager"

**建议**：
- 方案 A：合并为 `FinancialLedgerManager`，统一入口
- 方案 B：明确分层，`InvoiceManager` 为上层，`LedgerManager` 为下层，InvoiceManager 内部调用 LedgerManager

#### P1-2：ShipmentCostManager 边界模糊

**当前职责**：
1. `calculateMaterialCosts`：计算物料成本（FIFO/尾柜）
2. `effectShipmentCost`：成本生效（创建台账交易、更新台账余额）
3. `revokeShipmentCost`：成本撤销（删除台账交易、重算台账余额）

**问题**：
- 同时承担"成本计算"和"台账交易落账"两种职责
- 计算逻辑和落账逻辑耦合在一起

**建议**：
- 拆分为 `ShipmentCostCalculator`（纯计算）和 `ShipmentCostLedgerService`（落账）
- 或者明确 ShipmentCostManager 只负责计算，落账由 LedgerManager 负责

#### P1-3：ProductionManager 职责跨度大

**当前包含的职责**：
1. 排产申请（createScheduleForOrder）
2. 生产报告（submitProductionReport, deleteProductionReport）
3. 发货状态（syncDeliveryStatus, recalculateDeliveredQuantity）
4. 合同文件（generateContractFileIfPossible）
5. 物料收货（syncMaterialRequestReceivedQty）
6. 调厂管理（transferSchedule, revokeScheduleTransfer）
7. 合同-排产关联（bindScheduleToContract, unbindScheduleFromContract）
8. 核料流程（startMaterialReturn, completeMaterialReturn, revokeMaterialReturn, cancelMaterialReturn）

**问题**：
- 职责跨度大，覆盖排产的整个生命周期
- 合同、发货、核料属于不同生命周期横切点

**建议**：
- 考虑按生命周期阶段拆分：
  - `ProductionScheduleCreator`：排产创建
  - `ProductionReportManager`：生产报告
  - `ProductionDeliveryManager`：发货状态同步
  - `ProductionContractManager`：合同绑定
  - `ProductionTransferManager`：调厂管理
  - `ProductionMaterialReturnManager`：核料流程

---

## 三、优化建议

### 3.1 短期优化（P1 级别）

| 优化项 | 改动范围 | 风险 | 收益 |
|--------|----------|------|------|
| 重命名 MaterialCalculator 为 MaterialDemandCalculator | 仅命名 | 低 | 提高可读性 |
| 补充 BulkShipmentValidator 实现或移除 | 单个类 | 低 | 消除废弃代码 |
| 统一 ApprovalHandler/ApprovalManager 命名风格 | 命名 | 低 | 提高一致性 |

### 3.2 中期优化（P0 级别）

| 优化项 | 改动范围 | 风险 | 收益 |
|--------|----------|------|------|
| 拆分 StockManager | 大范围重构 | 中 | 降低单类复杂度，提高可维护性 |
| 拆分 MaterialCalculator | 中范围重构 | 中 | 职责清晰，便于独立测试 |
| 合并或分层 InvoiceManager + LedgerManager | 中范围重构 | 中 | 统一财务数据入口 |

### 3.3 长期优化（架构层面）

1. **明确 Manager 层的定位**
   - 当前 Manager 混合了多种角色，建议明确 Manager 层只承担"跨聚合事务协调"职责
   - 计算逻辑下沉到 Domain Service 或独立的 Calculator
   - 派生数据维护抽取为独立的 Projection Service

2. **按业务域分包**
   - 当前所有 Manager 都在同一个包下
   - 建议按业务域分包：
     - `manager.production`：ProductionManager, ProductionMaterialReturnManager
     - `manager.purchase`：PurchaseManager, MaterialDemandCalculator
     - `manager.inventory`：StockManager（拆分后的子 Manager）
     - `manager.financial`：InvoiceManager, LedgerManager, PaymentRequestManager
     - `manager.customs`：CustomsManager, SasManager
     - `manager.approval`：ApprovalManager, ApprovalHandler

3. **建立 Manager 层规范**
   - 单个 Manager 不超过 200 行
   - 单个 Manager 职责不超过 3 个核心方法
   - Manager 之间不相互调用（避免循环依赖）
   - Manager 只负责编排，不包含业务逻辑

---

## 四、总结

### 4.1 核心问题

1. **Manager 层定位模糊**：混合了应用编排、计算器、派生数据维护、外部集成等多种角色
2. **职责划分不够正交**：存在明显的职责重叠和边界模糊
3. **单类跨度过大**：StockManager、MaterialCalculator、ProductionManager 三个类承担了过多职责

### 4.2 改进方向

1. **短期**：命名规范化、消除废弃代码
2. **中期**：拆分大类、明确边界
3. **长期**：按业务域分包、建立 Manager 层规范

### 4.3 风险提示

- 拆分大类需要谨慎处理事务边界
- 合并 Manager 需要确保不引入循环依赖
- 建议采用渐进式重构，避免大爆炸式改动

---

**分析完成时间**：2026-04-07
**分析工具**：GLM5 in Trae
