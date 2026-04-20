# Manager 设计

> **应用场景**：封装跨模块协调逻辑
> 
> **注释规范**：参见 `comment-conventions.md`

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
| ✅ 同步更新多维度 | 更新汇总数据时，先更新明细维度，再汇总 |
| ✅ 聚合方向一致 | 细粒度 → 粗粒度，避免反向计算 |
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

---

## 典型职责示例

| 职责类型 | 示例方法 | 说明 |
|---------|---------|------|
| 跨模块协调 | `submitContract()` | 合同生效 → 同步物料需求、采购计划状态 |
| 状态同步 | `syncContractSchedules()` | 批量查询 → 内存计算 → 批量更新 |
| 文件生成 | `generateContractFileIfPossible()` | 条件判断 → 生成文件 → 关联实体 |
| 批量操作 | `bindSchedulesToContract()` | 多实体批量保存 |

---

## 状态同步示例

```java
/**
 * 合同生效后同步关联数据（排程、物料需求）
 */
public void submitContract(MaterialPurchaseContract contract) {
    // 步骤1：更新合同状态
    contract.submit();
    materialPurchaseContractRepository.save(contract);
    
    // 步骤2：同步关联数据
    syncContractSchedules(contract);
}

/**
 * 重算排程数量，更新物料需求采购状态
 */
private void syncContractSchedules(MaterialPurchaseContract contract) {
    // 步骤1：查询关联排程
    var purchaseSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());
    
    // 步骤2：逐个更新排程和物料需求
    for (MaterialPurchaseSchedule schedule : purchaseSchedules) {
        var request = schedule.getRequest();
        var allSchedules = materialPurchaseScheduleRepository.findByRequestId(request.getId());
        request.updateQuantity(allSchedules);
        materialRequestRepository.save(request);
        
        schedule.tidy();
        materialPurchaseScheduleRepository.save(schedule);
    }
    
    // 步骤3：更新物料需求采购状态
    for (MaterialRequest request : affectedRequests) {
        if (isPurchaseCompleted(request)) {
            completePurchase(request);
        } else {
            pendingPurchase(request);
        }
    }
}
```

---

## 批量操作示例

```java
/**
 * 批量绑定排程到合同，生成合同明细
 */
public void bindSchedulesToContract(MaterialPurchaseContract contract, List<Long> newScheduleIds) {
    // 步骤1：筛选匹配的排程
    var newSchedules = materialPurchaseScheduleRepository.findAllById(newScheduleIds)
        .stream()
        .filter(contract::isMatch)
        .toList();
    
    // 步骤2：合并已有排程
    var allSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());
    allSchedules.addAll(newSchedules);
    
    // 步骤3：生成合同明细
    contract.bindSchedules(allSchedules);
    
    // 步骤4：批量保存
    materialPurchaseContractEntryRepository.saveAll(contract.getEntries());
    materialPurchaseContractRepository.save(contract);
    materialPurchaseScheduleRepository.saveAll(allSchedules);
    
    // 步骤5：生成文件
    generateContractFileIfPossible(contract);
}
```

---

## 典型案例

- `application/service/manager/PurchaseManager.java`（采购业务协调）
- `application/service/manager/ProductionManager.java`（生产业务协调）