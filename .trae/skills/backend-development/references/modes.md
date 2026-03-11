# 开发模式

## 模式对比

| 模式 | 参考 | 设计要点 |
|------|------|----------|
| **简单模式** | Customer、Factory | 单表聚合根 |
| **高级模式** | MaterialPurchaseContract、BulkOrder | 主从聚合，跨聚合逻辑 |

---

## 简单模式

**适用场景：** 单表 CRUD，无复杂子实体，无跨聚合逻辑。

**参考：** `Customer`、`Factory`、`Supplier`

**设计要点：**
- 单表聚合根
- Service 内 save/delete/submit
- 状态变更 setStatus
- 唯一性校验：`findByIdNotEqualAndXxx` → `AssertionUtils.must`

**领域层：**
```java
@Entity
public class Customer extends AbstractDomainRoot {
    // 只做 tidy、find、remove
    // 不写 submit/canXxx
}
```

**Service 层：**
```java
@Service
public class CustomerService {
    @Transactional(rollbackFor = Exception.class)
    public CustomerDto save(CustomerDto dto) {
        Customer customer = Optional.ofNullable(dto.getId())
            .map(repo::require)
            .orElseGet(Customer::new);
        // 唯一性校验 → 设值 → save
        repo.save(customer);
        return converter.toDto(customer);
    }
}
```

**模板：** `assets/simple-mode-entity.java`、`assets/simple-mode-service.java`

---

## 高级模式

**适用场景：** 主从聚合、跨聚合逻辑、多状态流转。

**参考：** `MaterialPurchaseContract`、`BulkOrder`

**设计要点：**
- 主从聚合：tidy + addItems/removeItem
- 跨聚合：Manager 签合同/生成文件
- 状态机：多状态流转

**领域层：**
```java
@Entity
public class MaterialPurchaseContract extends AbstractDomainRoot {
    @OneToMany
    private List<MaterialPurchaseContractItem> items;
    
    // 领域方法
    public void tidy() { ... }
    public void addItems(List<ItemDto> dtos) { ... }
    public void removeItem(Long itemId) { ... }
}
```

**Service 层：**
```java
@Service
public class MaterialPurchaseContractService {
    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto save(MaterialPurchaseContractDto dto) {
        MaterialPurchaseContract contract = ...;
        contract.addItemsFromSchedules(dto.getItems());
        contract.tidy();
        return converter.toDto(repo.save(contract));
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void submit(Long id) {
        MaterialPurchaseContract contract = repo.require(id);
        // 状态校验
        manager.submit(contract); // 跨聚合逻辑
        repo.save(contract);
    }
}
```

**模板：** `assets/advanced-mode-entity.java`、`assets/advanced-mode-service.java`

---

## Repository 设计

### 简单模式

```java
public interface CustomerRepository extends DomainRepository<Customer, Long> {
    Optional<Customer> findByIdNotEqualAndCode(Long id, String code);
}
```

### 高级模式（下游选择上游）

```java
public interface BulkOrderRepository extends DomainRepository<BulkOrder, Long> {
    List<BulkOrder> findAvailableForBudget(List<BulkOrderStatus> statuses);
}
```

**命名规范：** `findAvailableXxxForYxx`

**Service 无需过滤：** Repository 方法一次性查全，过滤逻辑下沉到数据库层。

---

## 模式选择指南

```
1. 是否有子实体（Item/Entry/Fee）？
   ├─ 否 → 简单模式
   └─ 是 → 高级模式

2. 是否需要跨聚合逻辑（调用其他聚合）？
   ├─ 是 → 高级模式 + Manager
   └─ 否 → 简单模式
```
