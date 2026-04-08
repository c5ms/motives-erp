# Manager 职责划分重构分析报告

**分析日期**: 2026-04-07  
**分析人**: qwen3.5-plus

---

## 一、现有 Manager 清单

| Manager | 行数 | 公开方法 | 被引用 Service 数 | 核心职责 |
|---------|------|----------|------------------|----------|
| PurchaseManager | 336 | 14 | 5 | 采购合同、采购计划、物料需求状态联动 |
| ProductionManager | 368 | 16 | 9 | 生产排产、合同、核料、发货状态联动 |
| StockManager | 428 | 16 | 8 | 库存交易（入库/出库/调拨/盘点/样衣） |
| ShipmentCostManager | 187 | 9 | 1 | 大货走货成本计算（FIFO 出账） |
| InvoiceManager | 179 | 4 | - | 发票使用明细、剩余金额计算 |
| LedgerManager | 126 | 5 | - | 物料台账创建、发票信息同步 |
| PaymentRequestManager | 89 | 5 | - | 付款申请关联结算单汇总 |
| SasManager | 154 | 1 | - | 加贸手册与核注清单用量计算 |
| CustomsManager | 32 | 2 | - | 报关单与大货走货关联 |
| DevelopManager | 69 | 5 | - | 打样排产、报产汇总 |
| MaterialCalculator | 699 | 8+ | - | 物料需求计算（采购/生产） |
| BulkShipmentValidator | 71 | 1 | - | 走货前物料齐料校验 |
| ApprovalManager | 148 | 2 | - | 钉钉审批流程同步 |
| ApprovalHandler | 14 | 2 | 接口 | 审批处理器接口 |

---

## 二、职责正交性分析

### ✅ 划分合理的部分

1. **PurchaseManager**：职责清晰，专注采购合同 → 计划 → 需求链路
2. **ShipmentCostManager**：专注走货成本 FIFO 计算
3. **财务域 Manager 组**：InvoiceManager/LedgerManager/PaymentRequestManager 职责分离清晰
4. **SasManager/CustomsManager**：特殊贸易领域，职责独立

### ⚠️ 职责边界模糊的部分

#### 问题 1：StockManager 职责过重

**现状**：
- 428 行代码，16 个公开方法
- 同时处理：采购入库、调拨、盘点、生产退料、样衣签收/使用/交付

**问题**：
- 大货库存与样衣库存混在一起
- 方法数量过多，违反单一职责原则

**优化方案**：
```
StockManager (重构后)
├── confirmMaterialPurchaseReceipt
├── cancelMaterialPurchaseReceipt
├── confirmStockTransferOrder
├── cancelStockTransferOrder
├── confirmTransfer
├── cancelTransfer
├── collateInventory
└── processProductionReturn / revokeProductionReturn

SampleStockManager (新增)
├── confirmSampleReceipt
├── cancelSampleReceipt
├── confirmSampleUsage
├── cancelSampleUsage
├── confirmSampleDelivery
└── cancelSampleDelivery
```

---

#### 问题 2：ProductionManager 跨域依赖过多

**现状**：
- 368 行代码，16 个公开方法
- 依赖：大货订单、大货走货、生产报告、物料收货、调厂、合同、核料

**问题**：
- 核料流程与排产流程耦合
- 被 9 个 Service 引用，改动风险高

**优化方案**：
```
ProductionManager (重构后)
├── createScheduleForOrder
├── submitProductionReport
├── deleteProductionReport
├── syncDeliveryStatus
├── recalculateDeliveredQuantity
├── generateContractFileIfPossible
├── syncMaterialRequestReceivedQty
├── transferSchedule / revokeScheduleTransfer
└── bind/unbind/clearScheduleToContract

ProductionMaterialReturnManager (新增)
├── startMaterialReturn
├── completeMaterialReturn
├── revokeMaterialReturn
└── cancelMaterialReturn
```

---

#### 问题 3：MaterialCalculator 定位不清晰

**现状**：
- 699 行代码，既是计算器又直接更新实体
- 同时处理采购需求和生产需求计算

**问题**：
- 计算职责与更新职责混合
- 内部有 save/delete 等 Repository 操作

**优化方案**：
```
MaterialCalculator (纯计算)
├── calculatePurchaseDemand (仅返回计算结果)
├── calculateProductionDemand (仅返回计算结果)
├── resolveMaterial
├── calculateExpectedConsumeQty
└── calculateMaterialConsumption

MaterialRequestManager (新增，负责更新)
├── applyPurchaseDemandResult
├── applyProductionDemandResult
├── removePurchaseRequest
└── removeProductionRequest
```

---

#### 问题 4：ShipmentCostManager 与 MaterialCalculator 职责重叠

**现状**：
- `ShipmentCostManager.calculateMaterialCosts` 内部调用 `MaterialCalculator.calculateMaterialConsumption`

**优化方案**：
明确分工：
- `MaterialCalculator`：只负责解析物料和计算消耗量（无状态）
- `ShipmentCostManager`：负责 FIFO 出账逻辑和成本台账联动（有状态）

---

## 三、重构任务清单

### 高优先级

#### Task 1: 拆分 StockManager 的样衣库存职责

**目标**：创建 `SampleStockManager`

**涉及方法迁移**：
- `confirmSampleReceipt` → SampleStockManager
- `cancelSampleReceipt` → SampleStockManager
- `confirmSampleUsage` → SampleStockManager
- `cancelSampleUsage` → SampleStockManager
- `confirmSampleDelivery` → SampleStockManager
- `cancelSampleDelivery` → SampleStockManager

**依赖更新**：
- SampleOrderReceiptService
- SampleUsageService
- SampleOrderDeliveryService

**预计工作量**：2-3 小时  
**风险等级**：中（8 个 Service 依赖，但样衣方法相对独立）

---

#### Task 2: 拆分 ProductionManager 的核料职责

**目标**：创建 `ProductionMaterialReturnManager`

**涉及方法迁移**：
- `startMaterialReturn` → ProductionMaterialReturnManager
- `completeMaterialReturn` → ProductionMaterialReturnManager
- `revokeMaterialReturn` → ProductionMaterialReturnManager
- `cancelMaterialReturn` → ProductionMaterialReturnManager

**依赖更新**：
- ProductionMaterialReturnService

**预计工作量**：1-2 小时  
**风险等级**：低（仅 1 个 Service 主要依赖核料方法）

---

### 中优先级

#### Task 3: 分离 MaterialCalculator 的计算与更新职责

**目标**：创建 `MaterialRequestManager`

**涉及方法迁移**：
- 从 MaterialCalculator 移除所有 save/delete 操作
- 新增 `MaterialRequestManager.applyPurchaseDemandResult()`
- 新增 `MaterialRequestManager.applyProductionDemandResult()`
- 新增 `MaterialRequestManager.removePurchaseRequest()`
- 新增 `MaterialRequestManager.removeProductionRequest()`

**依赖更新**：
- BulkBomService
- BulkOrderService
- ProductionScheduleService
- MaterialPurchaseOrderService

**预计工作量**：3-4 小时  
**风险等级**：中（计算逻辑与更新逻辑需仔细分离）

---

### 低优先级

#### Task 4: 明确 ShipmentCostManager 与 MaterialCalculator 的分工

**目标**：重构方法职责

**改动**：
- `MaterialCalculator.calculateMaterialConsumption` 返回 `Map<Long, BigDecimal>`（纯计算）
- `ShipmentCostManager.calculateMaterialCosts` 调用上述方法后负责创建 BulkMaterialCost 实体

**预计工作量**：1 小时  
**风险等级**：低（仅 1 个 Service 引用）

---

## 四、执行顺序建议

```
1. Task 4 (ShipmentCostManager 分工明确) —— 风险最低，先验证重构流程
2. Task 2 (ProductionManager 核料拆分) —— 依赖单一，改动范围小
3. Task 1 (StockManager 样衣拆分) —— 依赖较多，需充分测试
4. Task 3 (MaterialCalculator 职责分离) —— 改动最大，放在最后
```

---

## 五、重构注意事项

1. **先写测试**：每个 Manager 重构前确保有单元测试覆盖
2. **小步提交**：每个 Task 单独提交，便于回滚
3. **保持向后兼容**：重构后的方法签名尽量保持兼容
4. **更新引用**：使用 `gitnexus_rename` 或 `gitnexus_context` 确认所有引用点

---

## 六、重构后的 Manager 架构

```
应用服务层 (application/service)
├── domain 域划分
│
├── 【采购域】
│   ├── PurchaseManager          — 采购合同/计划/需求联动
│   └── MaterialRequestManager   — 物料需求更新 (新增)
│
├── 【生产域】
│   ├── ProductionManager        — 排产/合同/发货联动
│   └── ProductionMaterialReturnManager — 核料流程 (新增)
│
├── 【库存域】
│   ├── StockManager             — 大货库存交易
│   └── SampleStockManager       — 样衣库存 (新增)
│
├── 【成本域】
│   ├── ShipmentCostManager      — 走货成本计算
│   └── MaterialCalculator       — 物料消耗计算 (纯函数)
│
├── 【财务域】
│   ├── InvoiceManager           — 发票管理
│   ├── LedgerManager            — 物料台账
│   └── PaymentRequestManager    — 付款申请
│
├── 【特殊贸易域】
│   ├── SasManager               — 加贸手册
│   └── CustomsManager           — 报关管理
│
├── 【开发域】
│   └── DevelopManager           — 打样管理
│
├── 【审批域】
│   ├── ApprovalManager          — 钉钉审批同步
│   └── ApprovalHandler          — 审批处理器接口
│
└── 【校验器】
    └── BulkShipmentValidator    — 走货前校验
```

---

## 七、验收标准

- [ ] 所有 Manager 的代码行数控制在 250 行以内
- [ ] 每个 Manager 只依赖一个领域的 Repository
- [ ] 公开方法数量不超过 10 个
- [ ] 单元测试覆盖率 >= 80%
- [ ] 所有 Service 编译通过
- [ ] 核心流程回归测试通过

---

*本文档由 qwen3.5-plus 分析生成*
