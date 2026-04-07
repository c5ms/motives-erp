# 实体设计

> **应用场景**：创建实体、定义字段约定、实现生命周期方法、设计实体关系

---

## 1. 创建简单实体

**核心规则**：
- 继承 `AbstractDomainRoot`
- 状态默认 `DRAFT`
- 唯一性字段 `unique=true, length=50-64`

**典型代码**：
```java
@Entity
@Table(name = "customer")
@Getter @Setter
public class Customer extends AbstractDomainRoot {

    // 客户编码（唯一标识，用于业务查询）
    @Column(name = "code", length = 64, unique = true)
    private String code;

    // 客户名称（必填字段，用于显示）
    @Column(name = "name", length = 200, nullable = false)
    private String name;

    // 客户状态（生命周期管理，默认草稿状态）
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    private CustomerStatus status = CustomerStatus.DRAFT;

    // 提交客户（业务方法：状态从草稿变为生效）
    public void submit() {
        AssertionUtils.must(this.status == CustomerStatus.DRAFT, "只有草稿可提交");
        this.status = CustomerStatus.ENABLED;
    }
}
```

**注意要点**：
- ✅ 状态枚举用 STRING，默认 DRAFT
- ✅ 唯一性字段指定 length（50-64）
- ❌ 禁止魔法值，状态用枚举

---

## 2. 创建主从结构实体

**核心规则**：
- 主实体 `@OneToMany(mappedBy="xxx", cascade=ALL, orphanRemoval=true)`
- 子实体 `@ManyToOne(fetch=LAZY)`
- 主实体提供集合管理方法：`addItem()`, `removeItem()`, `findItem()`

**典型代码**：
```java
@Entity
@Table(name = "material_purchase_contract")
@Getter @Setter
public class MaterialPurchaseContract extends AbstractDomainRoot {

    // 合同编号（唯一标识，用于业务查询）
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    // 合同状态（生命周期管理，默认草稿状态）
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    private MaterialPurchaseContractStatus status = MaterialPurchaseContractStatus.DRAFT;

    // 供应商（关联实体，避免只存ID）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    // 合同条目（主从关系，级联保存删除）
    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseContractItem> items = new ArrayList<>();

    // 添加条目（集合管理，维护双向关联）
    public void addItem(MaterialPurchaseContractItem item) {
        if (!this.items.contains(item)) {
            this.items.add(item);
            item.setContract(this);
        }
    }

    // 删除条目（集合管理，根据ID删除）
    public void removeItem(Long itemId) {
        this.items.removeIf(item -> item.hasTheSameId(itemId));
    }

    // 查找条目（集合查询，根据ID查找）
    public Optional<MaterialPurchaseContractItem> findItem(Long itemId) {
        if (itemId == null) return Optional.empty();
        return this.items.stream()
            .filter(item -> item.hasTheSameId(itemId))
            .findFirst();
    }
}

@Entity
@Table(name = "material_purchase_contract_item")
@Getter @Setter
public class MaterialPurchaseContractItem extends AbstractDomainRoot {

    // 关联合同（主从关系，懒加载）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id")
    private MaterialPurchaseContract contract;

    // 物料（关联实体，避免只存ID）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    // 数量（金额字段，避免精度丢失）
    @Column(name = "quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    // 单价（金额字段，避免精度丢失）
    @Column(name = "price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal price = BigDecimal.ZERO;
}
```

**注意要点**：
- ✅ 主实体管理集合，子实体不提供业务方法
- ✅ 子实体命名：Item（通用）、Entry（汇总）、Fee（费用）、Schedule（计划）
- ❌ 禁止子实体自己管理集合

---

## 3. 字段类型约定

### 3.1 唯一性字段

```java
// 客户编码（唯一标识，用于业务查询）
@Column(name = "code", length = 64, unique = true)
private String code;

// 合同编号（单据号，使用 OrderNo 值对象）
@Convert(converter = OrderNoJpaConverter.class)
@Column(name = "no", unique = true, length = 50)
private OrderNo no;
```

### 3.2 状态枚举

```java
// 客户状态（生命周期管理，默认草稿状态）
@Enumerated(EnumType.STRING)
@Column(name = "status", length = 32, nullable = false)
private CustomerStatus status = CustomerStatus.DRAFT;
```

### 3.3 金额字段

```java
// 合同总金额（金额计算，避免精度丢失）
@Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
private BigDecimal totalAmount = BigDecimal.ZERO;
```

### 3.4 日期字段

```java
// 签订日期（业务日期，用于报表统计）
@Column(name = "signing_date")
private LocalDate signingDate;

// 提交时间（时间戳，用于审计追踪）
@Column(name = "submitted_at")
private LocalDateTime submittedAt;
```

### 3.5 布尔字段

```java
// 是否客户指定（业务标志，用于区分客户物料）
@Column(name = "is_customer_specified", columnDefinition = "boolean default false")
private Boolean isCustomerSpecified = false;
```

### 3.6 关联字段

```java
// 供应商（关联实体，避免只存ID）
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "supplier_id")
private Supplier supplier;
```

### 3.7 值对象

```java
// 合同金额（强相关字段组合，便于复用）
@Embedded @NonNull
private ContractAmount amount = ContractAmount.empty();
```

### 3.8 JSON 字段

```java
// 尺码列表（JSON 列，使用 hibernate-types 库）
@Type(JsonType.class)
@Column(name = "sizes", columnDefinition = "JSON")
private List<String> sizes = new ArrayList<>();
```

---

## 4. 实现生命周期方法

**核心规则**：
- 使用 `@PrePersist`、`@PreUpdate`
- 方法名统一用 `tidy()`
- 只做汇总计算和状态机逻辑
- 禁止调用 Repository、耗时操作、其他业务方法

**典型代码**：
```java
@Entity
@Table(name = "production_schedule")
@Getter @Setter
public class ProductionSchedule extends AbstractDomainRoot {

    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionScheduleItem> items = new ArrayList<>();

    @Column(name = "schedule_qty")
    private Integer scheduleQty = 0;

    @Column(name = "purchase_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseAmount = BigDecimal.ZERO;

    // 生命周期方法（保存前自动执行汇总计算和状态机逻辑）
    @PrePersist
    @PreUpdate
    public void tidy() {
        // ✅ 计算：从子项到主表的汇总
        this.scheduleQty = this.items.stream()
            .mapToInt(i -> i.getScheduleQty() != null ? i.getScheduleQty() : 0)
            .sum();

        // ✅ 金额计算：使用 Hutool NumberUtil
        this.purchaseAmount = NumberUtil.mul(this.unitPrice, this.purchaseQuantity);

        // ✅ 状态机逻辑：根据条件自动切换状态
        if (this.contract != null) {
            this.status = switch (this.contract.getStatus()) {
                case DRAFT, REVOKED -> Status.CONTRACT_DRAFT;
                case EFFECTIVE -> Status.CONTRACT_EFFECTIVE;
            };
        } else {
            this.status = Status.CONTRACT_PENDING;
        }

        // ❌ 禁止：调用 Repository
        // ❌ 禁止：耗时操作
        // ❌ 禁止：调用其他业务方法
    }
}
```

**注意要点**：
- ✅ 计算从子项到主表的汇总
- ✅ 状态机根据条件自动切换状态
- ❌ 禁止调用 Repository
- ❌ 禁止耗时操作
- ❌ 禁止调用其他业务方法

---

## 5. 设计上下游实体关系

**核心规则**：
- 下游存储上游的一对一实体关系（而非只存 ID）
- 创建时从上游带出并持久化
- 提供静态 `create(上游实体)` 方法

**典型代码**：
```java
@Entity
@Table(name = "production_schedule")
@Getter @Setter
public class ProductionSchedule extends AbstractDomainRoot {

    // 销售订单（上游实体，用于关联查询）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    // 客户（从上游带出，避免额外查询）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 款式（从上游带出，避免额外查询）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    // 创建生产计划（从销售订单带出关联信息）
    public static ProductionSchedule create(BulkOrder bulkOrder) {
        var schedule = new ProductionSchedule();
        schedule.setBulkOrder(bulkOrder);
        schedule.setCustomer(bulkOrder.getCustomer());
        schedule.setStyle(bulkOrder.getStyle());
        return schedule;
    }
}
```

**注意要点**：
- ✅ 优势：查询效率高、DTO 简化
- ✅ 带出字段：从上游实体带出 Customer、Style 等常用字段