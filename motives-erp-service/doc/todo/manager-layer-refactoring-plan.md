# Manager 层职责划分优化方案

> **状态**：待评审  
> **日期**：2026-04-07  
> **范围**：`application/service/manager/` 下所有 Manager 类
**评审人** : GLM 5.1 

---

## 一、现状总览

| Manager | 行数 | 公开方法数 | 职责域 |
|---------|------|-----------|--------|
| ProductionManager | 368 | 16 | 排产、生产报告、发货同步、合同文件、物料收货、调厂、合同关联、核料 |
| StockManager | 428 | 15 | 采购入库、调拨、盘点、生产退料、样衣签收/领用/交付 |
| MaterialCalculator | 699 | 8 | 采购需求计算、生产需求计算、物料解析、核料消耗、走货消耗 |
| PurchaseManager | 336 | 9 | 合同CRUD、计划CRUD、物料需求状态、BOM进度 |
| InvoiceManager | 179 | 3 | 发票余额计算、收货发票状态 |
| ShipmentCostManager | 187 | 3 | 走货成本FIFO计算、台账出账 |
| LedgerManager | 126 | 4 | 台账创建/删除、发票信息同步 |
| SasManager | 154 | 1 | 加贸手册用量计算 |
| ApprovalManager | 148 | 2 | 钉钉审批发起/刷新 |
| PaymentRequestManager | 89 | 4 | 付款总额、确认/撤销/解绑 |
| DevelopManager | 69 | 4 | 打样排产、生产数同步 |
| CustomsManager | 32 | 2 | 报关单-走货关联 |
| BulkShipmentValidator | 71 | 1 | 走货校验（空实现） |
| ApprovalHandler | 14 | 接口 | 审批处理器 SPI |

**小计**：14 个类，约 2900 行代码。

---

## 二、核心问题

### 问题 1：ProductionManager 职责过重，严重不聚焦（高优先级）

16 个公开方法横跨 **6 个子域**：

```
ProductionManager
├── 排产管理      → createScheduleForOrder, transferSchedule, revokeScheduleTransfer
├── 合同关联      → bindScheduleToContract, unbindScheduleFromContract, clearSchedulesFromContract
├── 核料流程      → startMaterialReturn, completeMaterialReturn, revokeMaterialReturn, cancelMaterialReturn
├── 发货同步      → syncDeliveryStatus, recalculateDeliveredQuantity
├── 生产报告      → submitProductionReport, deleteProductionReport
├── 合同文件      → generateContractFileIfPossible
└── 物料收货同步  → syncMaterialRequestReceivedQty   ← 跨域！
```

其中 `syncMaterialRequestReceivedQty` 操作的是 `MaterialPurchaseReceipt`（采购域）和 `ProductionMaterialRequest`（生产域），本质是"收货确认后刷新生产需求"的跨域协调逻辑。

**影响**：
- 阅读和维护困难，修改任一子域的逻辑都需要理解整个类
- 6 个 Service 直接依赖它，任何一个子域变更都有误伤风险
- 违反单一职责原则，未来每个子域都会继续膨胀

### 问题 2：MaterialCalculator 跨采购/生产两个域（中优先级）

```
MaterialCalculator
├── 采购需求计算   → calculatePurchaseDemand(BulkMaterial, BulkOrder)
├── 采购需求计算   → calculatePurchaseDemand(MaterialPurchaseOrder)
├── 采购需求删除   → removePurchaseDemand × 3
├── 生产需求计算   → calculateProductionDemand
├── 物料解析       → resolveMaterial（共享）
├── 核料消耗计算   → calculateExpectedConsumeQty
└── 走货消耗计算   → resolveMaterialIds, calculateMaterialConsumption
```

采购需求和生产需求操作的是完全不同的实体（`MaterialRequest` vs `ProductionMaterialRequest`），只是共享了 `resolveMaterial` 解析逻辑。

**影响**：
- 699 行，是体量最大的 Manager
- 采购域和生产域变更互相影响，增加认知负担
- 修改采购需求逻辑可能误伤生产需求逻辑

### 问题 3：PurchaseManager 跨域更新生产域实体（中优先级）

`completePurchase` 和 `pendingPurchase` 方法内部：
- 更新 `MaterialRequest`（采购域 ✅ 合理）
- 更新 `BulkMaterial.progress`（生产域 ❌ 跨域）
- 更新 `BulkBom.demandQty/completedQty`（生产域 ❌ 跨域）

这是"采购完成后联动 BOM 进度"的跨域逻辑，当前直接操作生产域实体，缺少边界约束。

### 问题 4：过小的 Manager 存在必要性疑问（低优先级）

| Manager | 行数 | 问题 |
|---------|------|------|
| CustomsManager | 32 | 仅做简单的关联/取消关联，放在 Service 里即可 |
| BulkShipmentValidator | 71 | `validate()` 方法为空实现，且命名风格与其他 Manager 不一致 |

---

## 三、正交性矩阵

下表展示各 Manager 跨域操作的情况（⚠️ 表示跨域）：

| Manager | 采购域 | 生产域 | 库存域 | 财务域 |
|---------|--------|--------|--------|--------|
| PurchaseManager | ✅ 主 | ⚠️ 更新BOM进度 | | |
| ProductionManager | ⚠️ 读收货数据 | ✅ 主 | | |
| MaterialCalculator | ✅ 采购需求 | ✅ 生产需求 | | |
| StockManager | | | ✅ 主 | |
| ShipmentCostManager | | | | ✅ 主 |
| LedgerManager | | | | ✅ 主 |
| InvoiceManager | | | | ✅ 主 |
| PaymentRequestManager | | | | ✅ 主 |

理想状态：每个 Manager 只在一个域打 ✅。当前有 3 处跨域（PurchaseManager、ProductionManager、MaterialCalculator）。

---

## 四、优化方案

### 方案 A：拆分 ProductionManager（高优先级）

**目标**：每个 Manager 聚焦一个子域，方法数控制在 4-6 个。

| 新 Manager | 迁移方法 | 行数估算 |
|-----------|---------|---------|
| **ProductionScheduleManager** | createScheduleForOrder, transferSchedule, revokeScheduleTransfer, bindScheduleToContract, unbindScheduleFromContract, clearSchedulesFromContract, generateContractFileIfPossible | ~150行 |
| **ProductionReportManager** | submitProductionReport, deleteProductionReport | ~50行 |
| **ProductionDeliveryManager** | syncDeliveryStatus, recalculateDeliveredQuantity | ~80行 |
| **MaterialReturnManager** | startMaterialReturn, completeMaterialReturn, revokeMaterialReturn, cancelMaterialReturn | ~100行 |

`syncMaterialRequestReceivedQty` 建议移到 PurchaseManager（因为是采购收货触发的刷新）。

**迁移影响**：以下 6 个 Service 需要更新依赖注入：

| Service | 当前依赖 | 改为 |
|---------|---------|------|
| BulkOrderService | ProductionManager | ProductionScheduleManager |
| ProductionContractService | ProductionManager | ProductionScheduleManager |
| ProductionReportService | ProductionManager | ProductionReportManager |
| ProductionTransferService | ProductionManager | ProductionScheduleManager |
| DeliveryBookingService | ProductionManager | ProductionDeliveryManager |
| ProductionMaterialReturnService | ProductionManager | MaterialReturnManager |
| BulkShipmentService | ProductionManager | ProductionDeliveryManager |
| MaterialPurchaseReceiptService | ProductionManager.syncMaterialRequestReceivedQty | 移入 PurchaseManager |

### 方案 B：拆分 MaterialCalculator（中优先级）

```
MaterialCalculator（保留物料解析 + 走货消耗，~200行）
├── resolveMaterial              ← 共享逻辑
├── calculateExpectedConsumeQty  ← 核料
├── resolveMaterialIds           ← 走货
└── calculateMaterialConsumption ← 走货

PurchaseDemandCalculator（新，~250行）
├── calculatePurchaseDemand(BulkMaterial, BulkOrder)
├── calculatePurchaseDemand(MaterialPurchaseOrder)
├── removePurchaseDemand × 3
└── 采购需求相关私有方法

ProductionDemandCalculator（新，~250行）
├── calculateProductionDemand
└── 生产需求相关私有方法
```

`resolveMaterial` 保留在 MaterialCalculator 中，两个新 Calculator 依赖它。

**迁移影响**：

| Service | 当前依赖 | 改为 |
|---------|---------|------|
| BulkBomService | MaterialCalculator.calculatePurchaseDemand | PurchaseDemandCalculator |
| MaterialPurchaseOrderService | MaterialCalculator.calculatePurchaseDemand | PurchaseDemandCalculator |
| ProductionScheduleService | MaterialCalculator.calculateProductionDemand | ProductionDemandCalculator |
| ShipmentCostManager | MaterialCalculator.resolveMaterialIds/calculateMaterialConsumption | MaterialCalculator（不变） |

### 方案 C：PurchaseManager 跨域逻辑处理（中优先级）

`completePurchase` 中更新 BulkMaterial/BulkBom 进度的逻辑，两种处理方式：

| 方式 | 说明 | 优点 | 缺点 |
|------|------|------|------|
| **C1：标注跨域（推荐）** | 在方法和注释中明确标注"跨域协调"，保持现状 | 成本最低，不影响现有逻辑 | 治标不治本 |
| **C2：领域事件** | PurchaseManager 发布事件，生产域 Manager 监听处理 | 彻底解耦 | 引入事件机制，调试复杂度增加 |

**建议**：短期采用 C1（零成本），长期根据项目演进考虑 C2。

### 方案 D：清理过小的 Manager（低优先级）

| 操作 | 说明 |
|------|------|
| CustomsManager → 内联回 Service | 32 行逻辑移入 `CusExpRequestService` |
| BulkShipmentValidator → 删除 | `validate()` 为空实现，待有实际逻辑时再引入 |

### 方案 E：StockManager 拆分（暂不执行）

StockManager 虽有 428 行 15 个方法，但所有方法都遵循统一模式：

```
创建/找到 Stock → 创建 StockTransaction → tidyStock
```

职责是正交的（都是库存出入库操作），暂不拆分。如后续继续增长，可按业务场景拆为：

| 新 Manager | 方法 |
|-----------|------|
| MaterialStockManager | 采购入库、调拨、盘点、生产退料 |
| SampleStockManager | 样衣签收、领用、交付 |

---

## 五、执行计划

建议按以下顺序分批执行，每批可独立发布：

### 第一批：拆分 ProductionManager

- **范围**：方案 A
- **工作量**：约 1-2 天
- **风险**：中等（涉及 7 个 Service 更新依赖）
- **验证**：全量回归测试覆盖排产、报告、发货、核料流程
- **步骤**：
  1. 新建 4 个 Manager 类，迁移方法
  2. 更新 7 个 Service 的依赖注入
  3. 移除原 ProductionManager
  4. 执行全量回归测试

### 第二批：拆分 MaterialCalculator

- **范围**：方案 B
- **工作量**：约 1 天
- **风险**：低（依赖方向清晰）
- **验证**：BOM 确认、排产确认、走货成本计算测试
- **步骤**：
  1. 新建 PurchaseDemandCalculator、ProductionDemandCalculator
  2. 迁移对应方法，保留 resolveMaterial 在 MaterialCalculator
  3. 更新 4 个 Service/Manager 的依赖注入
  4. 执行回归测试

### 第三批：清理与标注

- **范围**：方案 C1 + 方案 D
- **工作量**：约 0.5 天
- **风险**：极低
- **步骤**：
  1. PurchaseManager.completePurchase/pendingPurchase 添加跨域标注注释
  2. CustomsManager 内联回 Service
  3. 删除 BulkShipmentValidator

---

## 六、预期收益

| 指标 | 优化前 | 优化后 |
|------|--------|--------|
| Manager 数量 | 14 | 17（+3 拆分，-2 清理） |
| 最大 Manager 行数 | 699（MaterialCalculator） | ~250 |
| 最大 Manager 方法数 | 16（ProductionManager） | ~7 |
| 跨域操作数 | 3 处 | 1 处（标注明确） |
| 单一职责达标率 | ~60% | ~90% |
