---
name: dev-backend
description: 开发后端 Spring Boot 代码，产出实体、Service、Controller、DTO。触发：创建或修改后端业务逻辑。
---

# 后端开发

## 设计理念

**快速交付优先，避免过度设计**。本项目采用模块化分层架构，但不追求完整的 DDD 战术模式。

| 要求级别 | 说明 |
|---------|------|
| **强约束** | 分层依赖清晰（Controller → Service → Repository），禁止违反依赖规则 |
| **建议** | 命名贴近业务语义，跨模块逻辑放 Manager |
| **不强求** | 完整聚合边界、领域事件、战术模式全套、所有逻辑写实体 |

## 软件设计原则

### SOLID 原则

| 原则 | 说明 | 示例 |
|------|------|------|
| **单一职责** | 一个类只做一件事 | ✅ `CustomerService` 只负责客户业务；❌ `CustomerService` 兼顾客户和订单 |
| **开闭原则** | 对扩展开放，对修改关闭 | ✅ 新增状态枚举值，不修改业务方法；❌ 新增状态后到处改 if-else |
| **里氏替换** | 子类可以替换父类 | ✅ `MaterialPurchaseContractItem` 和 `BulkOrderItem` 都继承 `AbstractDomainRoot` |
| **接口隔离** | 接口要小而专一 | ✅ `DomainRepository` 只提供基础 CRUD；❌ 一个接口包含所有可能的查询方法 |
| **依赖倒置** | 依赖抽象而非具体实现 | ✅ Service 依赖 `Repository` 接口；❌ Service 直接依赖具体实现类 |

### 代码整洁原则

| 原则 | 说明 |
|------|------|
| **命名要有意义** | `customerService` 优于 `cs`，`submitOrder()` 优于 `doIt()` |
| **方法要短小** | 一个方法不超过 20 行，只做一件事 |
| **避免重复** | 重复代码提取为方法或工具类，用 Hutool 避免 NPE 检查 |
| **注释要精简** | 注释说明"为什么"，代码说明"做什么" |
| **错误处理** | 用 `AssertionUtils.must()` 而非手写 if-throw |

### 重构原则

| 原则 | 说明 |
|------|------|
| **小步重构** | 每次只改一小部分，保证测试通过 |
| **先写测试** | 重构前先写测试，保证行为不变 |
| **提取方法** | 长方法拆分为多个小方法，每个方法一个职责 |
| **消除重复** | 发现重复代码立即提取，避免"以后再说" |

### 其他重要原则

| 原则 | 说明 | 应用场景 |
|------|------|---------|
| **DRY（Don't Repeat Yourself）** | 不要重复自己 | 重复代码提取到 `Converter` 或 `Manager` |
| **KISS（Keep It Simple, Stupid）** | 保持简单 | 能用 `repository.require()` 就不手写加载逻辑 |
| **YAGNI（You Aren't Gonna Need It）** | 不要过度设计 | 不预写未来可能用到的代码，不提前优化 |
| **迪米特法则** | 最少知识原则 | Service 不应知道 Repository 的内部实现细节 |

**关键提醒**：
- 这些原则是**指导**，不是**教条**
- **快速交付优先**，遇到冲突时选择更简单的方案
- 代码要先能工作，再考虑优化和重构

## 工作流程

1. **判定模式**
   - 是否有子实体（Item/Entry/Fee/Schedule）？
      - 否 → 简单模式（见 `references/entity-design.md` → 简单实体）
      - 是 → 高级模式（见 `references/entity-design.md` → 主从结构）
    - 是否需要跨模块协调逻辑？
      - 涉及 ≥2 个模块 + 有价值封装 → 高级模式 + Manager（见 `references/manager.md`）
      - 简单跨模块 → 直接在 Service 内处理
2. **领域层** → `references/entity-design.md`（实体设计、字段约定、生命周期方法）
3. **应用层**
   - Controller → `references/controller.md`
   - Model（DTO/VO/Query/Command）→ `references/model.md`
   - Converter → `references/converter.md`
   - Service → `references/service.md`
   - Manager（可选）→ `references/manager.md`
4. **查询接口** → `references/query.md`（查询/搜索、Repository）
5. **操作权限** → `references/model.md`（Action 定义）<br>`references/service.md`（权限校验）

## 代码目录结构

```
motives-erp-service/src/main/java/com/motiveschina/erp/
├── domain/                          # 领域层
│   ├── bulk/                        # 大货模块（order/shipment/bom/budget）
│   ├── material/                    # 物料模块（purchase/develop/inventory）
│   ├── production/                  # 生产模块
│   └── sys/                         # 系统模块（字典、配置）
│
├── application/                     # 应用层
│   ├── controller/                  # Controller（REST 入口）
│   ├── service/                     # Service（用例入口）
│   │   └── manager/                 # Manager（跨模块协调）
│   ├── model/                       # Model（DTO/VO/Query/Command）
│   │   ├── dto/                     # 数据传输对象
│   │   ├── vo/                      # 简单信息对象
│   │   ├── query/                   # 查询条件
│   │   └── command/                 # 命令对象
│   ├── converter/                   # Converter（实体↔DTO转换）
│   └── actions/                     # Action（操作权限定义）
│
└── framework/                       # 框架层（基础设施）
    ├── core/                        # 核心基类（AbstractDomainRoot、DomainRepository）
    ├── utils/                       # 工具类（AssertionUtils、Specifications）
    └── core/action/                 # Action 基础设施（ActionManager、Allow）
```

## 分层依赖关系

### 调用方向

```
Controller → Service → Repository/Manager/Converter → Domain
    ↓          ↓            ↓
  Model      Model        Framework
```

**关键路径**：
- Controller 接收 HTTP 请求，调用 Service
- Service 实现业务逻辑，调用 Repository（持久化）、Manager（跨模块）、Converter（转换）
- Converter 实体↔DTO 转换，返回给 Controller

### 依赖规则

| 调用方 | 允许调用 | 禁止调用 |
|--------|---------|---------|
| **Controller** | Service | Repository、Manager、Converter、Domain、其他 Controller |
| **Service** | Repository、Manager、Converter、Domain | Controller、其他 Service、**EntityManager** |
| **Manager** | Repository、Domain | Service、**EntityManager** |
| **Converter** | Domain、Model（DTO/VO） | Repository、Service、Manager |
| **Domain（实体）** | 无（实体不调用其他类） | 所有应用层类（Service、Controller 等） |

### 核心禁止规则

1. **禁止 Controller 直连 Repository/Manager/Converter**：必须通过 Service
2. **禁止 Service 互调**：Service 不能调用其他 Service，跨模块逻辑放 Manager
3. **禁止注入 EntityManager**：应用层不得操作持久化上下文，只能通过 Repository
4. **禁止 Domain 调用应用层**：实体不依赖 Service/Controller 等
5. **禁止 VO 嵌套**：VO 必须是平层结构，不能嵌套其他 VO 对象

### 事务控制规则

| 层级 | 是否加事务 | 说明 |
|------|----------|------|
| **Service** | ✅ 加 `@Transactional` | 控制事务边界 |
| **Manager** | ❌ 不加事务 | 在 Service 事务内执行，可多次 save |
| **Repository** | ❌ 不加事务 | 在 Service 事务内执行 |

## 范式索引

| 范式 | 应用场景 | 参考文件 |
|------|---------|---------|
| **领域层** | | |
| 实体设计 | 创建实体、定义字段约定、实现生命周期方法、设计实体关系 | `entity-design.md` |
| **应用层** | | |
| Service 设计 | 实现业务用例、跨模块协调、事务控制、权限校验 | `service.md` |
| Controller 设计 | 提供 REST API、处理 HTTP 请求 | `controller.md` |
| Model 设计 | 定义 DTO/VO/Query/Command、定义操作权限 | `model.md` |
| Converter 设计 | 实现实体↔DTO 转换、挂 $action、补平外键 | `converter.md` |
| Manager 设计 | 封装跨模块协调逻辑、优化 N+1 查询 | `manager.md` |
| **查询层** | | |
| 查询设计 | 实现列表查询、搜索接口、Repository 查询方法 | `query.md` |

## 技术方法

### 1. 数据汇总计算方法

用数据库 `SUM()` 而不是内存累加。

```java
@Query("SELECT COALESCE(SUM(t.changeQty), 0) FROM StockTransaction t WHERE t.stock.id = :stockId")
BigDecimal sumChangeQtyByStockId(@Param("stockId") Long stockId);

// 使用
var totalQty = stockTransactionRepository.sumChangeQtyByStockId(stockId);
stock.updateQuantity(totalQty);
```

---

### 2. N+1 查询优化

一次查询 + 内存关联，避免循环查询数据库。

```java
// ❌ 错误：N+1 查询
for (var entry : entries) {
    var items = itemRepository.findByEntryId(entry.getId());  // N 次查询
}

// ✅ 正确：一次查询 + 内存关联
var entries = entryRepository.findByContractId(contractId);
var items = itemRepository.findByContractId(contractId);

for (var entry : entries) {
    var entryItems = items.stream()
        .filter(item -> item.getContractEntry().hasTheSameId(entry))
        .toList();
}
```

---

### 3. 金额累加处理

用 Hutool `NumberUtil.add/mul`，避免手写 null 检查。

```java
// ❌ 错误：手写累加
BigDecimal totalAmount = BigDecimal.ZERO;
for (var item : items) {
    if (item.getAmount() != null) {
        totalAmount = totalAmount.add(item.getAmount());
    }
}

// ✅ 正确：使用 NumberUtil
settledQty = NumberUtil.add(settledQty, item.getSettledQty());
this.purchaseAmount = NumberUtil.mul(this.unitPrice, this.purchaseQuantity);
```

---

### 4. 事件溯源模式

事件表记录每次变更，sum 回放当前状态。

```java
// 事件表：记录入库/出库
@Entity
public class StockTransaction {
    private StockTransactionType direction;  // IN/OUT
    private BigDecimal changeQty;            // IN为正，OUT为负
    private StockTransactionBiz biz;         // 业务类型
}

// 计算当前库存：sum 所有事件
@Query("SELECT COALESCE(SUM(t.changeQty), 0) FROM StockTransaction t WHERE t.stock.id = :stockId")
BigDecimal sumChangeQtyByStockId(@Param("stockId") Long stockId);
```


---

### 5. 状态机实现

在 `tidy()` 生命周期方法中根据条件自动切换状态。

```java
@PrePersist
@PreUpdate
public void tidy() {
    if (this.contract != null) {
        this.status = switch (this.contract.getStatus()) {
            case DRAFT, REVOKED -> Status.CONTRACT_DRAFT;
            case EFFECTIVE -> Status.CONTRACT_EFFECTIVE;
        };
    }
}
```

---

### 6. 批量操作优化

用 `saveAll` 批量保存，用 `findAllById` 一次查询关联对象。

```java
// ✅ 批量保存
materialPurchaseScheduleRepository.saveAll(purchaseSchedules);

// ✅ 一次查询关联对象
var bulkOrders = bulkOrderRepository.findAllById(bulkOrderIds);
var map = bulkOrders.stream().collect(toMap(BulkOrder::getId, Function.identity()));

for (var dto : dtos) {
    var bulkOrder = map.get(dto.getBulkOrderId());  // 内存关联
}
```

---

## 常见技术问题速查

| 问题 | ✅ 正确做法 | ❌ 错误做法 |
|------|-----------|-----------|
| **加载实体** | `repository.require(id)` | `repository.getById(id)` + 手动判空 |
| **判断 ID 相同** | `entity.hasTheSameId(other)` | `Objects.equals(entity.getId(), other.getId())` |
| **金额累加** | `NumberUtil.add(BigDecimal.ZERO, value)` | 手写 null 检查 + add |
| **数据汇总** | 数据库 `SUM()` 查询，或者查询出所有相关数据做事件回放 | 内存循环累加 |
| **批量保存** | `repository.saveAll(entities)` | 循环 `repository.save(entity)` |
| **N+1 查询** | 一次查询 + 内存关联 | 循环查询数据库 |
| **唯一性校验** | `AssertionUtils.must(repo.findByIdNotEqualAndCode(id, code).isEmpty(), ...)` | 手写查询 + 手动判空 |
| **子实体管理** | 主实体提供 `addItem/removeItem/findItem` | 子实体自己管理集合 |
| **生命周期方法** | `tidy()` 只做汇总计算 | `tidy()` 调用 Repository 或业务方法 |