# Manager 设计

> **应用场景**：封装跨模块协调逻辑

---

## 定位

| 层级 | 定位 |
|------|------|
| Service | 用户操作入口（接收请求、权限校验、事务控制） |
| Manager | 业务逻辑核心（封装业务规则、处理级联更新） |

---

## 什么逻辑应该在 Manager

| 放入 Manager | 保留在 Service |
|-------------|---------------|
| 跨实体的状态联动 | 简单 CRUD |
| 一个业务动作更新多个聚合根 | 单表查询 |
| 有业务含义的状态流转 | DTO 转换 |
| 需要内部查询关联数据 | 参数校验 |
| 多个 Service 共享的逻辑 | 事务控制 |

**判断口诀**：`跨实体、有联动、可复用` → Manager

---

## 什么时候创建新 Manager

| 情况 | 是否新建 |
|------|---------|
| 新业务模块有跨实体协调逻辑 | ✅ 新建 |
| 现有 Manager 职责已满 | ✅ 新建 |
| 只有一个 Service 需要用 | ❌ 放 Service |
| 逻辑简单，不值得封装 | ❌ 放 Service |

---

## 写 Manager 的核心原则

| 原则 | 说明 |
|------|------|
| ❌ 调用 Service | Manager 是被 Service 调用的 |
| ❌ 加 `@Transactional` | 事务由 Service 控制 |
| ❌ 接收 DTO 作为参数 | 使用领域对象 |
| ❌ 返回 DTO | 返回领域对象或 void |
| ✅ 方法命名表达业务动作 | `createScheduleForOrder` 而非 `request` |
| ✅ 业务规则判断放 Manager | 参数格式校验放 Service |

---

## 判断逻辑归属

| 判断类型 | 责任层 |
|----------|--------|
| 业务规则判断 | Manager |
| 数据存在性判断 | Manager |
| 参数格式校验 | Service |
| 权限校验 | Service |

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