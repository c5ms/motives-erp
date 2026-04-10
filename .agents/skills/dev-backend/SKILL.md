---
name: dev-backend
description: 开发后端 Spring Boot 代码，产出实体、Service、Controller、DTO。触发：创建或修改后端业务逻辑。
---

# 后端开发

## 核心原则

- **快速交付优先**：避免过度设计，不追求完整 DDD 战术模式
- **单向依赖**：高层依赖低层，低层不依赖高层（Controller → Service → Repository）
- **向稳定方依赖**：依赖抽象（接口）而非具体实现
- **单一职责**：一个类只做一件事
- **DRY**：重复代码提取到 Converter 或 Manager
- **KISS**：能用简单方案就不用复杂方案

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
5. **操作权限** → `references/model.md`（Action 定义）`references/service.md`（权限校验）
6. **代码审查** → 检查写出的代码是否符合所有范式和原则

## 分层设计

### 目录结构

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

### 依赖规则

| 调用方 | 允许调用 | 禁止调用 |
|--------|---------|---------|
| **Controller** | Service | Repository、Manager、Converter、Domain、其他 Controller |
| **Service** | Repository、Manager、Converter、Domain | Controller、其他 Service、**EntityManager** |
| **Manager** | Repository、Domain | Service、EntityManager |
| **Converter** | Domain、Model（DTO/VO） | Repository、Service、Manager |
| **Domain（实体）** | 无（实体不调用其他类） | 所有应用层类（Service、Controller 等） |


## 范式索引

| 范式 | 应用场景 | 参考文件 |
|------|---------|---------|
| **实体设计** | 创建实体、定义字段约定、实现生命周期方法、设计实体关系 | `entity-design.md` |
| **Service 设计** | 实现业务用例、跨模块协调、事务控制、权限校验 | `service.md` |
| **Controller 设计** | 提供 REST API、处理 HTTP 请求 | `controller.md` |
| **Model 设计** | 定义 DTO/VO/Query/Command、定义操作权限（**$action 序列化为 boolean**） | `model.md` |
| **Converter 设计** | 实现实体↔DTO 转换、挂 $action、补平外键 | `converter.md` |
| **Manager 设计** | 封装跨模块协调逻辑 | `manager.md` |
| **查询设计** | 实现列表查询、搜索接口、Repository 查询方法 | `query.md` |

### Action 机制要点

后端 `Allow.java` 有 `@JsonValue` 注解，序列化时只输出 boolean，前端收到的是简单布尔值：

```java
// Allow.java - 只序列化 allow 字段
@JsonValue
private boolean allow = true;
private String denyReason;  // 不传递给前端
```

```json
// 前端收到
{ "$action": { "edit": false, "submit": true } }
```

前端 DTO 不要写成 `{ allow: boolean }` 嵌套形式。


## 常见技术方案


### 事件溯源模式

用事件回放机制更新实体最新状态（如库存计算）。

```java
// 事件表：记录入库/出库
@Entity
public class StockTransaction {
    private StockTransactionType direction;  // IN/OUT
    private BigDecimal changeQty;            // IN为正，OUT为负
}

// 计算当前库存：sum 所有事件
@Query("SELECT COALESCE(SUM(t.changeQty), 0) FROM StockTransaction t WHERE t.stock.id = :stockId")
BigDecimal sumChangeQtyByStockId(@Param("stockId") Long stockId);

```

### N+1 查询优化

一次查询 + 内存关联，避免循环查询数据库。

```java
// ✅ 正确：一次查询 + 内存关联
var entries = entryRepository.findByContractId(contractId);
var items = itemRepository.findByContractId(contractId);

for (var entry : entries) {
    var entryItems = items.stream()
        .filter(item -> item.getContractEntry().hasTheSameId(entry))
        .toList();
}
```

### 批量操作优化

用 `saveAll` 批量保存，用 `findAllById` 一次查询关联对象。

```java
// ✅ 批量保存
materialPurchaseScheduleRepository.saveAll(purchaseSchedules);

// ✅ 一次查询关联对象
var bulkOrders = bulkOrderRepository.findAllById(bulkOrderIds);
var map = bulkOrders.stream().collect(toMap(BulkOrder::getId, Function.identity()));
```
### 其他方案速查

| 方案 | ✅ 正确做法 | ❌ 错误做法 |
|------|-----------|-----------|
| **事务控制** | Service 加 `@Transactional`，Manager 不加 | Manager 加事务 |
| **事件回放** | `SUM(出入库记录)` 计算当前库存 | 内存累加 `a = a - b` |
| **金额计算** | `NumberUtil.add(a, b)` | 手写 null 检查 + add |
| **数据汇总** | 数据库 `SUM()` 查询 | 内存循环累加 |
| **批量保存** | `repository.saveAll(entities)` | 循环 `save()` |
| **业务检查** | `AssertionUtils.must(condition, "错误信息")` | 手写 if-throw |
| **加载实体** | `repository.require(id,'错误信息')` 保证实体存在 | `getById(id)` + 手动判空 |
| **业务异常** | `BusinessException.of("错误信息")` | 其他异常类型 |
| **判断 ID 相同** | `entity.hasTheSameId(other)` | `Objects.equals(entity.getId(), other.getId())` |
| **子实体管理** | 主实体提供 `addItem/removeItem/findItem` | 子实体自己管理集合 |
| **生命周期方法** | `tidy()` 只做汇总计算 | `tidy()` 调用 Repository 或业务方法 |
