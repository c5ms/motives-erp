# 领域实体设计

领域层位于 `domain/*`，按限界上下文分子包。

## 目录结构

```
domain/
├── bulk/
│   ├── order/
│   │   ├── BulkOrder.java           # 聚合根
│   │   ├── BulkOrderItem.java       # 子实体
│   │   ├── BulkOrderStatus.java     # 枚举
│   │   └── BulkOrderRepository.java # Repository 接口
│   ├── shipment/
│   ├── bom/
│   └── budget/
├── material/
├── develop/
└── sys/
```

---

## 简单模式实体

**适用场景**：单表 CRUD，无复杂子实体。

**基础**：继承 `AbstractDomainRoot`，自动拥有 `id`、`createdTime` 等字段。

```java
@Entity
public class Customer extends AbstractDomainRoot {
    
    @Column(length = 64, unique = true)
    private String code;
    
    @Column(length = 128)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 32)
    private CustomerStatus status = CustomerStatus.DRAFT;
    
    // 简单领域方法
    public void tidy() { }
}
```

**设计要点：**
- 单表聚合根
- 状态字段用枚举
- 简单 tidy() 方法可放实体

---

## 高级模式实体

**适用场景：** 主从聚合、多状态流转。

```java
@Entity
public class MaterialPurchaseContract extends AbstractDomainRoot {
    
    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseContractItem> items = new ArrayList<>();
    
    @Enumerated(EnumType.STRING)
    @Column(length = 32)
    private MaterialPurchaseContractStatus status = MaterialPurchaseContractStatus.DRAFT;
    
    // 领域方法
    public void tidy() {
        recalculate();
    }
    
    public void addItem(MaterialPurchaseContractItem item) {
        if (!this.items.contains(item)) {
            this.items.add(item);
            item.setContract(this);
        }
    }
    
    public void removeItem(Long itemId) {
        this.items.removeIf(item -> item.hasTheSameId(itemId));
    }
    
    public MaterialPurchaseContractItem findItem(Long itemId) {
        return this.items.stream()
            .filter(item -> item.hasTheSameId(itemId))
            .findFirst()
            .orElse(null);
    }
    
    private void recalculate() {
        this.totalAmount = this.items.stream()
            .map(MaterialPurchaseContractItem::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
```

**设计要点：**
- 主从聚合：tidy + addItems/removeItem/findItem
- 领域方法：低成本高复用的状态流转方法可放实体
- **不提供** updateItem（破坏封装）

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

## Repository 接口

详见 `repository.md`。

```java
public interface BulkOrderRepository extends DomainRepository<BulkOrder, Long> {
    // 自定义查询方法
}
```