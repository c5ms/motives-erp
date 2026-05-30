# 实体设计

> **应用场景**：创建实体、定义字段约定、实现生命周期方法、设计实体关系
>
> **注释规范**：参见 `comment-conventions.md`

***

## 1. 创建简单实体

### 规则清单（必须遵守）

| 规则   | 明确定义                                                    | 代码示例                                                     |
| ---- | ------------------------------------------------------- | -------------------------------------------------------- |
| 继承基类 | 继承 `AbstractDomainRoot` 获得 id/version/createAt/updateAt | `public class Customer extends AbstractDomainRoot`       |
| 状态枚举 | 使用 `@Enumerated(EnumType.STRING)`，建议默认值 `DRAFT`（如有草稿状态） | `private CustomerStatus status = CustomerStatus.DRAFT`   |
| 编码字段 | `unique=true`，长度根据业务需要选择                                | `@Column(name = "code", length = 64, unique = true)`     |
| 名称字段 | `length=200, nullable=false`                            | `@Column(name = "name", length = 200, nullable = false)` |
| 金额字段 | 根据业务需要设置精度和 scale                                       | `@Column(precision = 19, scale = 4)`                     |
| 日期字段 | 使用 `LocalDate`（不含时分秒）                                   | `private LocalDate signingDate`                          |

### 关键示例

```java
@Entity
@Table(name = "customer")
@Getter @Setter
public class Customer extends AbstractDomainRoot {

    @Column(name = "code", length = 64, unique = true)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    private CustomerStatus status = CustomerStatus.DRAFT;

    public void submit() {
        AssertionUtils.must(this.status == CustomerStatus.DRAFT, "只有草稿可提交");
        this.status = CustomerStatus.ENABLED;
    }
}
```

***

## 2. 创建主从结构实体

### 规则清单（必须遵守）

| 规则    | 明确定义                                                    | 代码示例                                                                                 |
| ----- | ------------------------------------------------------- | ------------------------------------------------------------------------------------ |
| 主实体关联 | `@OneToMany(mappedBy, cascade=ALL, orphanRemoval=true)` | `@OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)` |
| 子实体关联 | `@ManyToOne(fetch=LAZY)`                                | `@ManyToOne(fetch = FetchType.LAZY)`                                                 |
| 集合管理  | 主实体提供 `addItem/removeItem/findItem`                     | `public void addItem(MaterialPurchaseContractItem item)`                             |
| 子实体命名 | Item/Entry/Fee/Schedule（不用 List/Detail）                 | `MaterialPurchaseContractItem`                                                       |

### 关键示例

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
}
```

***

## 3. 生命周期方法

### 聚合原则（先原子，后汇总）

| 原则           | 说明                 |
| ------------ | ------------------ |
| **原子数据先计算**  | 子实体（如 Item）的数据先计算  |
| **汇总数据后聚合**  | 主实体（如 Order）从子实体汇总 |
| **数据流向：细→粗** | SKU → 订单，明细 → 汇总   |

**正确示例**：

1. 先调用 `orderItem.updateScheduleProgress()`（SKU 维度计算）
2. 再调用 `order.updateScheduleProgress()`（订单维度汇总）

**反例（禁止）**：

- 订单维度单独计算排产进度（不汇总 SKU）
- 两套数据独立计算（可能导致不一致）

### 规则清单（必须遵守）

| 规则                | 明确定义                       | 代码示例                                        |
| ----------------- | -------------------------- | ------------------------------------------- |
| 使用注解              | `@PrePersist`、`@PreUpdate` | `@PrePersist @PreUpdate public void tidy()` |
| 方法命名              | 统一使用 `tidy()`              | `public void tidy()`                        |
| ❌ 禁止调用 Repository | 会导致递归或事务问题                 | 不调用 `repository.save()`                     |
| ❌ 禁止耗时操作          | 影响保存性能                     | 不调用远程 API                                   |
| ❌ 禁止调用业务方法        | 保持职责单一                     | 不调用 `submit()`                              |

### 关键示例

```java
@PrePersist
@PreUpdate
public void tidy() {
    this.scheduleQty = this.items.stream()
        .mapToInt(i -> i.getScheduleQty() != null ? i.getScheduleQty() : 0)
        .sum();

    if (this.contract != null) {
        this.status = switch (this.contract.getStatus()) {
            case DRAFT, REVOKED -> Status.CONTRACT_DRAFT;
            case EFFECTIVE -> Status.CONTRACT_EFFECTIVE;
        };
    }
}
```

***

## 4. 上下游实体关系

### 规则清单（必须遵守）

| 规则       | 明确定义                           | 代码示例                                                           |
| -------- | ------------------------------ | -------------------------------------------------------------- |
| 下游存储上游实体 | 存储 `@ManyToOne` 关系，不只存 ID      | `@ManyToOne private BulkOrder bulkOrder`                       |
| 创建时从上游带出 | Customer、Style 等常用字段从上游复制      | `schedule.setCustomer(bulkOrder.getCustomer())`                |
| 提供静态工厂方法 | `public static Xxx create(上游)` | `public static ProductionSchedule create(BulkOrder bulkOrder)` |

### 关键示例

```java
@Entity
public class ProductionSchedule extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    public static ProductionSchedule create(BulkOrder bulkOrder) {
        var schedule = new ProductionSchedule();
        schedule.setBulkOrder(bulkOrder);
        schedule.setCustomer(bulkOrder.getCustomer());
        return schedule;
    }
}
```

