# Manager 设计

> **应用场景**：封装跨模块协调逻辑、优化 N+1 查询

---

## 1. 创建 Manager（跨模块协调）

**核心规则**：
- 注入多个 Repository
- 允许 `repository.save/delete`
- 不加 `@Transactional`（由 Service 控制事务边界）
- 不调用 Service

**典型代码**：
```java
@Component
@RequiredArgsConstructor
public class PurchaseManager {

    private final MaterialPurchaseContractRepository contractRepository;
    private final MaterialPurchaseScheduleRepository scheduleRepository;

    // 提交合同（跨模块操作）
    public void submitContract(MaterialPurchaseContract contract) {
        contract.submit();
        contractRepository.save(contract);

        var schedules = scheduleRepository.findByContractId(contract.getId());
        for (var schedule : schedules) {
            signupContract(schedule);
            schedule.tidy();
            scheduleRepository.save(schedule);
        }
    }

    // 删除合同（清理关联数据）
    public void deleteContract(MaterialPurchaseContract contract) {
        var schedules = scheduleRepository.findByContractId(contract.getId());
        schedules.forEach(MaterialPurchaseSchedule::clearContract);
        scheduleRepository.saveAll(schedules);
        contractRepository.delete(contract);
    }
}
```

**注意要点**：
- ✅ 判断标准：涉及 ≥2 个模块 + 有价值封装
- ✅ Manager 可以多次 save（Service 控制事务）
- ❌ 不调用 Service

---

## 2. N+1 优化（一次查询 + 内存关联）

**核心规则**：
- 一次查询所有需要的数据
- 内存中用 `hasTheSameId()` 关联
- 批量保存

**典型代码**：
```java
// ✅ 正确：一次查询 + 内存关联
public void refreshContractReceiptTotals(MaterialPurchaseContract contract) {
    var entries = entryRepository.findByContractId(contract.getId());
    var items = itemRepository.findByContractIdAndReceiptStatusIn(contract.getId(), statuses);

    for (var entry : entries) {
        var entryItems = items.stream()
            .filter(item -> item.getContractEntry().hasTheSameId(entry))
            .toList();
        entry.update(entryItems);
    }
    entryRepository.saveAll(entries);
}

// ❌ 错误：N+1 查询
public void refreshContractReceiptTotals(MaterialPurchaseContract contract) {
    var entries = entryRepository.findByContractId(contract.getId());
    for (var entry : entries) {
        var items = itemRepository.findByEntryId(entry.getId());  // N 次查询
        entry.update(items);
        entryRepository.save(entry);
    }
}
```

**注意要点**：
- ✅ 一次查询，内存关联
- ✅ 批量 `saveAll`
- ❌ 禁止循环查询数据库