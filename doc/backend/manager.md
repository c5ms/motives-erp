# Manager 设计

> **应用场景**：封装跨模块协调逻辑，处理实体间交互
> 
> **注释规范**：参见 `comment-conventions.md`

---

## 定位

| 层级 | DDD 定位 | 定位 | 对象 |
|------|---------|------|------|
| Service | Application Service | 聚合根处理者（导入、解析、校验、增删改查）、流程编排 | 聚合根 |
| Manager | Domain Service | 领域经理（实体间交互、业务核心逻辑） | 实体 |

---

## 核心设计原则

| 原则 | 说明 |
|------|------|
| **Manager 之间隔离** | Manager 不能依赖其他 Manager，避免循环依赖 |
| **命名简洁** | 命名体现核心职责，如 `CostManager`、`LedgerManager` |
| **尽量不派发助手** | 核心逻辑由 Manager 自己处理，仅在必要时提取纯计算辅助类 |
| **入口函数简洁** | 入口函数体现完整业务步骤，避免无意义转发 |
| ❌ 调用 Service | Manager 是被 Service 调用的 |
| ❌ 加 `@Transactional` | 事务由 Service 控制 |
| ❌ 接收 DTO 作为参数 | 使用领域对象 |
| ❌ 返回 DTO | 返回领域对象或 void |

---

## 入口函数设计哲学

> **核心思想**：Manager（Domain Service）作为领域经理，对业务执行合理性负责
>
> **职责边界**：业务合理性 = 执行合理性（不含触发合理性，触发合理性由 Service 负责）

| 原则 | 说明 | 示例 |
|-----|------|------|
| **入口函数在最前面** | Manager 的入口函数放在类最前面，private 方法在后 | `generateSummary` → `revokeSummary` → `deleteSummary` → `buildXxx` |
| **入口函数负责执行合理性** | 参数完整性 + 业务规则 + 循环内判断 | `must(cost != null)`<br>`must(shipment.canCost())` |
| **入口函数对下游调度负责** | 循环内判断确保内部步骤可执行 | `must(shipment.canCost())` → 决定是否执行 `buildCosts` |
| **内部函数只执行** | 不校验、不判断，信任上游 | `buildCostsForShipment()` 无校验，直接执行 |
| **入口函数简洁，体现大步骤** | 入口函数简洁，每个步骤是"循环+判断"或单行调用 | 步骤1 → 步骤2 → 步骤3（循环+判断） |

### 循环内判断原则

| 场景 | 处理方式 | 说明 |
|-----|---------|------|
| **写入/生效场景** | 严格校验，阻断流程 | 业务规则必须满足，否则阻断整个流程 |
| **删除/撤销场景** | 柔性处理，跳过继续 | 数据不存在是正常场景，跳过继续处理其他数据 |

---

## Service 与 Manager 校验分工

> **核心共识**：Service 负责"是否应该调用"，Manager 负责"调用的是否合理"

| 校验类型 | Service（Application Service） | Manager（Domain Service） |
|---------|------------------------------|-------------------------|
| **业务触发合理性** | ✅ 负责："是否应该调用 Manager" | ❌ 不负责 |
| **业务执行合理性** | ❌ 不负责 | ✅ 负责："调用的是否合理" |
| **参数完整性** | ✅ 聚合根加载 | ✅ 校验（防御性） |
| **权限校验** | ✅ 负责 | ❌ 不负责 |
| **循环内步骤判断** | ❌ 不负责 | ✅ 调度负责 |

### 示例对比

| 场景 | Service 校验（触发合理性） | Manager 校验（执行合理性） |
|-----|------------------------|------------------------|
| **成本单提交** | `must(cost.status == DRAFT)` → 是否应该触发提交 | `must(shipment.canCost())` → 是否可以入账 |
| **成本单撤销** | `must(cost.status == EFFECTIVE)` → 是否应该触发撤销 | 台账是否有出账 → 是否可以回退 |

> **关键区别**：触发合理性 vs 执行合理性，非双重校验，职责不同

---

## 什么逻辑应该在 Manager

| 放入 Manager | 保留在 Service |
|-------------|---------------|
| 跨实体的状态联动 | 简单 CRUD（针对聚合根） |
| 一个业务动作更新多个聚合根 | 单表查询 |
| 有业务含义的状态流转 | DTO 转换 |
| 需要内部查询关联数据 | 参数格式校验 |
| 多个 Service 共享的逻辑 | 事务控制 |

**判断口诀**：`跨实体、有联动、可复用` → Manager

---

## 辅助类必要性判断

> **定位**：辅助类是 Manager 的工具箱，封装复杂逻辑以简化 Manager 代码

| 场景 | 是否提取辅助类 | 说明 |
|------|---------------|------|
| 某个算法封装（FIFO、汇率转换） | ✅ 可提取 | 独立的技术实现，可复用 |
| 某种中间结果类/计算类 | ✅ 可提取 | 简化 Manager 代码，增加清晰度 |
| 有状态变更的逻辑 | ❌ Manager 自己处理 | 状态变更必须在 Manager 层 |
| Manager 方法拆分 | ✅ 拆分 private 方法 | 符合拆分标准时才拆分 |
| 多个 Manager 共享的逻辑 | ✅ 可提取 | 复用性高 |

**方法拆分标准**：
- 可独立理解 → 每个方法有独立概念，不依赖上下文
- 有复用价值 → 多处调用或未来可能复用
- 增加清晰度 → 让主入口看到完整业务全貌

> **警告**：不以行数判定是否该封装独立函数

**辅助类位置**：`manager/support/`

**辅助类命名**：以 Calculator、Builder 等结尾，如 `BulkCostCalculator`

**辅助类职责**：只负责计算/封装，无状态变更（状态变更必须在 Manager 层）

**调用方**：Service/Manager 都可以直接调用辅助类

---

## 方法嵌套深度

> **判断标准**：每层是否增加独立价值，而非硬性数字限制

| 原则 | 说明 |
|-----|------|
| 每层增加价值 | 转发层无价值应删除，有独立业务逻辑应保留 |
| 不以层数硬性限制 | 3层/5层是噪音，价值判定才是标准 |
| 主入口清晰 | 避免太多间接逻辑干扰阅读理解 |

---

## 什么时候创建新 Manager

| 情况 | 是否新建 |
|------|---------|
| 新业务模块有跨实体协调逻辑 | ✅ 新建 |
| 现有 Manager 职责已满 | ✅ 新建 |
| 只有一个 Service 需要用 | ❌ 放 Service |
| 逻辑简单，不值得封装 | ❌ 放 Service |

---

## 快速决策流程

```
是否涉及多个实体？
  ├─ 否 → 放 Service
  └─ 是 ↓
       是否有状态联动？
         ├─ 否 → 放 Service
         └─ 是 ↓
              是否多个 Service 需要用？
                ├─ 否 → 可放 Service
                └─ 是 → 放 Manager
```

---

## 入口函数设计示例

```java
/**
 * 成本管理器
 * 负责走货成本的全生命周期管理
 */
@Component
@RequiredArgsConstructor
public class CostManager {

    private final BulkCostCalculator bulkCostCalculator;  // 辅助类（纯计算）
    private final ShipmentCostLedgerRepository costLedgerRepository;

    /**
     * 生成成本账
     * 场景：成本单提交生效
     * 流程：台账扣减 → 删除旧明细 → 按出货单生成各主体费用明细 → 标记状态
     */
    public void generateSummary(BulkShipmentCost cost) {
        // 入口校验：参数完整性 + 业务合理性
        AssertionUtils.must(cost != null, "成本单不能为空");
        AssertionUtils.must(cost.getStatus() == BulkShipmentCostStatus.EFFECTIVE, "成本单未生效");

        // 步骤1：台账扣减（调用辅助类）
        for (var mc : cost.getMaterialCosts()) {
            if (mc.getBulkShipment() != null && mc.getBulkShipment().getShipDate() != null) {
                bulkCostCalculator.applyShipmentCost(List.of(mc), mc.getBulkShipment().getShipDate());
            }
        }

        // 步骤2：删除旧明细
        deleteSummary(cost.getId());

        // 步骤3：按出货单生成各主体费用明细
        var shipments = shipmentRepository.findByShipmentCost_Id(cost.getId());
        for (var shipment : shipments) {
            // 循环内判断：写入场景严格校验
            AssertionUtils.must(shipment.canCost(), "成衣已入成本账，不能重复入账");
            
            buildCostsForShipment(shipment, context);
            
            shipment.markCostLedgered();
            shipmentRepository.save(shipment);
        }

        buildOtherFeeCosts(cost, shipments);
    }

    /**
     * 撤销成本账
     * 场景：成本单撤销
     * 流程：台账回退 → 删除成本账 → 还原状态
     */
    public void revokeSummary(BulkShipmentCost cost) {
        // 入口校验：参数完整性
        AssertionUtils.must(cost != null, "成本单不能为空");

        // 步骤1：台账回退（调用辅助类）
        bulkCostCalculator.revokeShipmentCost(cost.getMaterialCosts());

        // 步骤2：删除成本账 + 还原状态
        var shipments = shipmentRepository.findByShipmentCost_Id(cost.getId());
        for (var shipment : shipments) {
            if (shipment == null) continue;  // 删除场景柔性处理
            revokeCost(shipment.getId());
        }
    }

    // 内部方法（不暴露给 Service）
    private void deleteSummary(Long costId) {
        costLedgerRepository.deleteByShipmentCostId(costId);
    }

    private void revokeCost(Long bulkShipmentId) {
        var shipment = shipmentRepository.findById(bulkShipmentId).orElse(null);
        if (shipment == null) return;  // 柔性处理
        
        costLedgerRepository.deleteByBulkShipmentId(bulkShipmentId);
        shipment.clearCostLedgered();
        shipmentRepository.save(shipment);
    }
    
    private void buildCostsForShipment(BulkShipment shipment, CostBuildContext context) {
        buildMaterialCosts(shipment, context);
        buildMarkupCosts(shipment, context);
        buildProcessingCost(shipment, context);
        // ...
    }
}
```

---

## N+1 优化

```java
// ✅ 正确：一次查询 + 内存关联
var entries = entryRepository.findByContractId(contract.getId());
var items = itemRepository.findByContractId(contract.getId());

for (var entry : entries) {
    var entryItems = items.stream()
        .filter(item -> item.getContractEntry().hasTheSameId(entry))
        .toList();
    entry.update(entryItems);
}
```

---

## 典型职责示例

| 职责类型 | 示例方法 | 说明 |
|---------|---------|------|
| 跨模块协调 | `submitContract()` | 合同生效 → 同步物料需求、采购计划状态 |
| 状态同步 | `syncContractSchedules()` | 批量查询 → 内存计算 → 批量更新 |
| 文件生成 | `generateContractFileIfPossible()` | 条件判断 → 生成文件 → 关联实体 |
| 批量操作 | `bindSchedulesToContract()` | 多实体批量保存 |

---

## 典型案例

- `application/manager/CostManager.java`（成本管理）
- `application/manager/LedgerManager.java`（台账管理）
- `application/manager/ProfitManager.java`（利润管理）
- `application/manager/support/BulkCostCalculator.java`（辅助类示例）