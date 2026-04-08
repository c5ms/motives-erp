## 背景与说明

本文由 **Cursor Composer** 对以下目录进行静态阅读分析后产出：

- `motives-erp-service/src/main/java/com/motiveschina/erp/application/service/manager`

目标是回答三个问题：

- **Manager 的划分是否合理**
- **职责是否正交（Orthogonal）**
- **是否有划分优化空间（可落地的改造方向）**

> 说明：本文是“结构与职责边界”视角的设计评审，不涉及业务正确性的验收。

---

## 目录现状（类清单）

该目录下当前包含 14 个类型：

- `ApprovalManager`
- `ApprovalHandler`（接口）
- `BulkShipmentValidator`
- `CustomsManager`
- `DevelopManager`
- `InvoiceManager`
- `LedgerManager`
- `MaterialCalculator`
- `PaymentRequestManager`
- `ProductionManager`
- `PurchaseManager`
- `SasManager`
- `ShipmentCostManager`
- `StockManager`

---

## 粗分：它们在做什么（按“角色”分组）

从代码形态上看，这些类不是同一种“Manager”：

- **应用编排/跨聚合事务协调（Coordinator/Orchestrator）**
  - `ProductionManager`：排产生命周期 + 发货同步 + 合同绑定 + 核料流程发起/结束（跨度大）
  - `PurchaseManager`：采购合同/采购计划/物料需求状态联动（跨度中等）
  - `StockManager`：入库/撤销、调拨确认/撤销、盘点、核料余料入库与撤销、样衣相关库存（跨度很大）

- **计算器/纯计算（Calculator）**
  - `MaterialCalculator`：采购需求/生产需求计算 + “走货成本消耗量”计算 + “核料理论消耗”计算（体量最大、概念最多）
  - `ShipmentCostManager`（半计算半落账）：FIFO/尾柜出账的成本拆分 + 台账交易生效/撤销

- **领域状态刷新/派生数据维护（Projection/Derived State Maintainer）**
  - `PaymentRequestManager`：从结算单汇总付款申请总额、确认/撤销结算单支付状态
  - `InvoiceManager`：发票剩余金额、发票使用明细衍生表、收货明细开票金额与状态
  - `LedgerManager`：结算单创建/删除台账、同步台账发票信息

- **外部集成与回调分发（Integration + Dispatcher）**
  - `ApprovalManager`：钉钉审批实例拉取 + 数据映射 + 结果分发给 `ApprovalHandler`

- **轻量联动更新（小工具型）**
  - `CustomsManager`：关务申报单与出货单的 `cusExpDecId` 字段联动

- **规则校验（Validator）**
  - `BulkShipmentValidator`：名义上是“出货校验”，但目前对外 `validate()` 为空实现，内部有两个未被调用的校验方法

- **领域算法复用（清晰的“跨服务复用点”）**
  - `SasManager`：加贸手册/核注清单用量的统一增量/回退计算（注释中明确“避免 service 相互依赖”的动机）

---

## 是否正交：结论与证据

### 结论一：**“manager” 包当前并非同一层级概念，职责不完全正交**

主要表现为：

- **同名后缀（Manager）下混合了多种角色**
  - 有的更像 Application Service（编排事务、跨聚合联动），有的更像 Domain Service（计算/规则），有的只是 Projection/派生字段维护。
  - 这会导致调用方难以预期“Manager 的抽象承诺”：到底是“领域能力入口”，还是“纯计算工具”，还是“外部系统适配器”。

- **跨边界的派生数据维护被分散在多个 Manager**
  - 例如：发票相关派生数据在 `InvoiceManager`，台账发票信息同步在 `LedgerManager`；走货成本又在 `ShipmentCostManager` 里直接对台账交易落账。
  - 这些能力都在“财务/成本/台账”相近语义域中，但目前分散为多个入口，边界主要由历史演进决定，而不是统一的语义划分。

### 结论二：**存在明显的“单类跨度过大”（尤其是 `StockManager`、`MaterialCalculator`、`ProductionManager`）**

- `StockManager` 同时覆盖：
  - 采购收料入库、调拨、盘点、核料余料、样衣（打样）库存出入库等多个业务子域。
  - 这类“全能 StockManager”通常会成为后续改动的热点，且容易引入隐性耦合（新增一个库存业务，顺手就往这里塞）。

- `MaterialCalculator` 同时覆盖：
  - 采购需求计算（面向采购计划）
  - 生产需求计算（面向齐料/发料）
  - 核料理论消耗计算
  - 走货成本消耗量计算（给 `ShipmentCostManager` 用）
  - 它已经不是“单一计算器”，而是“物料相关计算的杂合体”。

- `ProductionManager` 同时覆盖：
  - 排产创建、生产报产同步、发货状态同步、合同文件生成与绑定、调厂、核料流程状态推进。
  - 这些都围绕“生产排产”展开，但仍可拆为更正交的子能力（尤其是合同、发货、核料属于不同生命周期横切点）。

### 结论三：**部分 Manager 的命名与行为不一致或过于抽象**

- `CustomsManager`：目前仅做出货单字段联动更新，更像 `CustomsShipmentLinker` / `CusExpDecLinkService` 这类“关联维护器”。
- `BulkShipmentValidator`：对外 `validate()` 为空，名实不符；目前只是一组未被挂接的校验函数。
- `ApprovalManager`：既做“钉钉审批实例到领域对象的映射”，又做“审批结果事件分发”。两个职责耦在一起，后续扩展审批来源/表单字段时容易膨胀。

### 结论四：**也有划分比较清晰、相对正交的例子**

- `SasManager`：
  - 明确服务于“加贸手册用量统一计算”，提供增量/回退两种模式。
  - 注释中明确“避免 service 相互依赖”，属于很好的“跨服务复用点”。

---

## 主要职责交叉点（当前风险点）

以下不是“代码错误”，而是**边界与演进风险**：

- **台账/成本/发票三者的边界**
  - `LedgerManager`：创建/删除台账、同步台账发票信息
  - `InvoiceManager`：发票剩余、收货开票状态（影响收货、结算、对账）
  - `ShipmentCostManager`：以台账为基础做 FIFO/尾柜出账并落交易
  - 风险：后续新增“成本调整/冲回/对账规则”时，容易不知道应该进哪个 Manager，或者造成多处同时改。

- **“库存”作为横切基础能力**
  - `StockManager` 覆盖过多业务路径：采购收料、调拨、盘点、核料余料、样衣。
  - 风险：一个子域的库存规则变更，可能无意影响另一个子域的库存事件处理（尤其是撤销/回滚路径）。

- **生产流程编排与子域耦合**
  - `ProductionManager` 内部已经直接依赖 `MaterialCalculator`、多个 Repository，并推进多种状态。
  - 风险：新增生产流程节点（例如齐料校验、发料策略、产线异常处理）时会继续膨胀。

---

## 优化空间：建议的“更正交”划分（不引入过度设计）

下面的建议优先遵循：**同目录下的类型应当属于同一层级抽象**。如果仍保留 `manager` 包，建议至少把它的语义收敛为“应用层编排器（Application Orchestrators）”，把纯计算与派生数据维护拆出去。

### 建议 A：把 `manager` 包收敛为“应用编排器”，其余拆到更语义化的包

- **保留在 `application/service/manager`（偏编排）**
  - `ProductionManager`（或拆分后保留其“排产编排入口”）
  - `PurchaseManager`
  - `StockManager`（建议拆分后保留一层薄编排）
  - `ApprovalManager`（建议拆分适配/映射后保留分发编排）

- **迁出：纯计算/领域算法**
  - `MaterialCalculator` → `application/service/calculator` 或更语义化 `application/service/material/` 下的 `MaterialDemandCalculator`、`ShipmentMaterialConsumptionCalculator` 等
  - `ShipmentCostManager` 的“计算部分”与“落账部分”可拆：
    - `ShipmentCostCalculator`（纯计算产出 `BulkMaterialCost`）
    - `ShipmentCostEffectService`（生效/撤销：写 `MaterialLedgerTransaction`）

- **迁出：派生数据维护/投影刷新**
  - `InvoiceManager`、`LedgerManager`、`PaymentRequestManager`
  - 可考虑统一在 `application/service/refresh` / `application/service/projection` / `application/service/derived` 之类的包（取名以团队习惯为准）

- **迁出：外部系统适配**
  - `ApprovalManager` 中“钉钉实例拉取 + 字段映射”的部分拆到 `application/integration/ding/`（或现有 Ding 相关包），`ApprovalManager` 仅做 orchestration + handler 分发。

### 建议 B：对跨度最大的类做“按业务子域拆分”（保守拆分）

#### `StockManager` 拆分建议（按 Biz 分类）

- `PurchaseStockService`：采购收料入库/撤销（`MATERIAL_PURCHASE_RECEIPT`）
- `TransferStockService`：调拨确认/撤销（`MATERIAL_TRANSFER`）
- `CollateStockService`：盘点（`COLLATE`）
- `ProductionReturnStockService`：核料余料入库/撤销（`PRODUCTION_MATERIAL_RETURN`）
- `SampleStockService`：样衣签收/使用/交付及撤销（`SAMPLE_*`）

拆分后保留一个薄的 `StockManager`（可选）作为 façade，避免调用方大面积改动；或者直接让调用方按业务子域依赖更具体的 service。

#### `MaterialCalculator` 拆分建议（按“产物”而非按调用方）

把“计算的产物类型”作为拆分依据更正交：

- `MaterialPurchaseDemandCalculator`：输入（BOM+订单）输出（MaterialRequest/Item）
- `ProductionMaterialDemandCalculator`：输入（排产+物料清单）输出（ProductionMaterialRequest/Item）
- `MaterialExpectedConsumeCalculator`：输入（ProductionMaterialRequest）输出（expectedConsumeQty）
- `ShipmentMaterialConsumptionCalculator`：输入（BOM物料+出货明细）输出（materialId→consumeQty）

这样后续任何功能需要“走货消耗量”，不会误依赖整坨 `MaterialCalculator`。

#### `ProductionManager` 拆分建议（按生命周期横切点）

最小可行拆分：

- `ProductionScheduleLifecycleService`：排产创建、调厂（transfer/revoke）、合同绑定/解绑（如果合同仍归生产侧）
- `ProductionReportService`：报产提交/删除与已生产数同步
- `ProductionDeliverySyncService`：根据 `DeliveryBooking` / `BulkShipment` 同步交付状态
- `ProductionMaterialReturnService`：核料流程 start/complete/revoke/cancel（与库存侧更清晰对接）

### 建议 C：补齐或移除“空壳类型”，避免目录噪音

- `BulkShipmentValidator`
  - 目前 `validate(ProductionSchedule schedule)` 为空，但内部 `validateMaterialReady/validateMaterialSettled` 具备可用逻辑。
  - 两个选择（二选一即可）：
    - **补齐**：在 `validate()` 中明确调用哪些校验（并在调用方 service 中挂接）。
    - **移除**：如果暂时不启用校验，删除该类或挪到 `doc/todo` 记录待办，避免“看起来有校验、实际上没有”。

---

## 命名层面的建议（帮助调用方预期行为）

当前 `Manager` 的语义不一致，建议对“角色”做命名区分，减少误用：

- **编排类**：`*Manager` 或 `*Coordinator`（偏跨聚合、跨仓储、多状态推进）
- **纯计算**：`*Calculator` / `*Resolver`（无副作用或副作用极少）
- **派生数据刷新**：`*Refresher` / `*Projection` / `*DerivedStateService`
- **外部集成适配**：`*Client` / `*Adapter` / `*Mapper`

例如：

- `CustomsManager` → `CustomsShipmentLinkService`（或类似表达“关联维护”）
- `ApprovalManager` 拆后：`DingApprovalMapper` + `ApprovalDispatcher`

---

## 总结（给出明确回答）

- **是否划分合理**：部分合理（如 `SasManager` 目标清晰），但整体上 `manager` 包混合了多层次概念（编排/计算/派生数据/集成），导致目录语义不统一。
- **职责是否正交**：不完全正交。主要问题是“同类后缀承诺不一致”和“少数类跨度过大导致隐性耦合风险”。
- **优化空间**：存在，且可用“收敛 manager 包语义 + 拆分超大类 + 迁出纯计算与派生刷新 + 补齐空壳校验”四步渐进落地，不需要一次性大重构。

