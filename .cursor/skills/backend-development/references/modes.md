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

## 上下游实体关系

### 设计原则

下游业务依赖上游时，**下游实体存储上游的一对一实体关系**，而非只存 ID。

```
BulkOrder（大货订单）
    ↓
ProductionSchedule（排产）
    ├─ 继承 customer（从 BulkOrder 带出并持久化）
    ├─ 继承 style（从 BulkOrder 带出并持久化）
    └─ 关联 factory
    ↓
BulkShipment（走货单）
    ├─ 继承 customer
    ├─ 继承 style
    ├─ 继承 bulkOrder
    └─ 继承 factory（从 ProductionSchedule）
```

### 实体设计

```java
@Entity
public class ProductionSchedule extends AbstractDomainRoot {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;  // 关联上游订单
    
    // 从上游继承并持久化
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;    // 从 BulkOrder 带出
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;          // 从 BulkOrder 带出
    
    // 创建时从上游带出
    public static ProductionSchedule create(BulkOrder bulkOrder) {
        var schedule = new ProductionSchedule();
        schedule.setBulkOrder(bulkOrder);
        schedule.setCustomer(bulkOrder.getCustomer());  // 继承
        schedule.setStyle(bulkOrder.getStyle());        // 继承
        return schedule;
    }
}
```

### 优点

| 维度 | 说明 |
|------|------|
| 查询效率 | 实体直接关联，减少 JOIN 层级 |
| DTO 简化 | 嵌入 VO 即可，无需手动填充冗余字段 |
| 前端渲染 | 统一访问方式：`row.style?.styleNo` |

---

## DTO 设计

### 嵌入 VO，避免冗余字段

**❌ 错误：**
```java
public class BulkShipmentCostDto {
    private String styleNo;           // 冗余
    private String styleDescription;  // 冗余
    private String customerName;      // 冗余
}
```

**✅ 正确：**
```java
public class BulkShipmentCostDto {
    private Long styleId;
    private StyleVo style;       // 包含 styleNo、styleDescription
    
    private Long customerId;
    private CustomerVo customer; // 包含 shortName、name
}
```

### Converter 填充

```java
if (entity.getStyle() != null) {
    dto.setStyleId(entity.getStyle().getId());
    var styleVo = new StyleVo();
    styleVo.setId(entity.getStyle().getId());
    styleVo.setStyleNo(entity.getStyle().getStyleNo());
    styleVo.setStyleDescription(entity.getStyle().getStyleDescription());
    dto.setStyle(styleVo);
}
```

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
