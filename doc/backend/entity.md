# 实体设计

> **应用场景**：创建实体、定义字段约定、实现生命周期方法、设计实体关系

---

## 1. 创建简单实体

| 规则 | 说明 |
|------|------|
| 继承 `AbstractDomainRoot` | 自动拥有 id/version/createAt/updateAt |
| 状态默认 `DRAFT` | 使用枚举，禁止魔法值 |
| 唯一性字段 `unique=true` | length=50-64 |
| 状态枚举用 STRING | `@Enumerated(EnumType.STRING)` |

```java
@Entity
@Table(name = "customer")
@Getter @Setter
public class Customer extends AbstractDomainRoot {

    @Column(name = "code", length = 64, unique = true)
    private String code;

    @Column(name = "name", length = 200, nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    private CustomerStatus status = CustomerStatus.DRAFT;

    public void submit() {
        AssertionUtils.must(this.status == CustomerStatus.DRAFT, "只有草稿可提交");
        this.status = CustomerStatus.ENABLED;
    }
}
```

---

## 2. 创建主从结构实体

| 规则 | 说明 |
|------|------|
| 主实体 `@OneToMany(mappedBy, cascade=ALL, orphanRemoval=true)` | 级联保存删除 |
| 子实体 `@ManyToOne(fetch=LAZY)` | 懒加载 |
| 主实体提供集合管理方法 | `addItem/removeItem/findItem` |
| 子实体命名 | Item/Entry/Fee/Schedule |

```java
@Entity
public class MaterialPurchaseContract extends AbstractDomainRoot {

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseContractItem> items = new ArrayList<>();

    public void addItem(MaterialPurchaseContractItem item) {
        if (!this.items.contains(item)) {
            this.items.add(item);
            item.setContract(this);
        }
    }

    public void removeItem(Long itemId) {
        this.items.removeIf(item -> item.hasTheSameId(itemId));
    }

    public Optional<MaterialPurchaseContractItem> findItem(Long itemId) {
        return this.items.stream()
            .filter(item -> item.hasTheSameId(itemId))
            .findFirst();
    }
}
```

---

## 3. 字段类型约定

| 类型 | 约定 | 示例 |
|------|------|------|
| 唯一性字段 | `length=50-64, unique=true` | `@Column(name = "code", length = 64, unique = true)` |
| 状态枚举 | `STRING, 默认 DRAFT` | `@Enumerated(EnumType.STRING)` |
| 金额字段 | `precision=19, scale=4` | `@Column(precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)` |
| 日期字段 | `LocalDate` | `@Column(name = "signing_date")` |
| 布尔字段 | `Boolean, 默认 false` | `@Column(name = "is_xxx", columnDefinition = "boolean default false")` |
| 关联字段 | `@ManyToOne(fetch=LAZY)` | 懒加载 |
| 值对象 | `@Embedded` | 强相关字段组合 |
| JSON 字段 | `@Type(JsonType.class)` | 使用 hibernate-types |

---

## 4. 生命周期方法

| 规则 | 说明 |
|------|------|
| 使用 `@PrePersist`、`@PreUpdate` | 保存前自动执行 |
| 方法名统一 `tidy()` | 只做汇总计算和状态机 |
| ❌ 禁止调用 Repository | 会导致递归或事务问题 |
| ❌ 禁止耗时操作 | 影响保存性能 |
| ❌ 禁止调用其他业务方法 | 保持职责单一 |

```java
@PrePersist
@PreUpdate
public void tidy() {
    // ✅ 汇总计算
    this.scheduleQty = this.items.stream()
        .mapToInt(i -> i.getScheduleQty() != null ? i.getScheduleQty() : 0)
        .sum();

    // ✅ 状态机
    if (this.contract != null) {
        this.status = switch (this.contract.getStatus()) {
            case DRAFT, REVOKED -> Status.CONTRACT_DRAFT;
            case EFFECTIVE -> Status.CONTRACT_EFFECTIVE;
        };
    }
}
```

---

## 5. 上下游实体关系

| 规则 | 说明 |
|------|------|
| 下游存储上游实体关系 | 而非只存 ID |
| 创建时从上游带出 | Customer、Style 等常用字段 |
| 提供静态 `create(上游)` 方法 | 便于创建 |

```java
@Entity
public class ProductionSchedule extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;  // 从上游带出

    public static ProductionSchedule create(BulkOrder bulkOrder) {
        var schedule = new ProductionSchedule();
        schedule.setBulkOrder(bulkOrder);
        schedule.setCustomer(bulkOrder.getCustomer());
        return schedule;
    }
}
```