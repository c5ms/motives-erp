# 领域模型中外键 ID 字段重构为实体关系的技术方案

## 背景

当前系统中存在大量使用 `Long xxxId` 字段存储外键关系的情况，而非使用 JPA 的 `@ManyToOne`、`@OneToOne` 等实体关系注解。这种方式虽然简单，但存在以下问题:

1. **无法利用 JPA 的级联操作** - 需要手动管理关联实体的加载和保存
2. **查询复杂** - 需要手动编写 JOIN 查询，无法使用 `@EntityGraph`
3. **类型不安全** - ID 字段无法体现关联的实体类型
4. **代码重复** - 需要在多处手动处理 ID 与实体的转换

## 当前问题分析

### 典型案例：BulkOrder#productionScheduleId

```java
// 当前实现
@Column(name = "production_schedule_id")
private Long productionScheduleId;

// ProductionSchedule 侧已经是@OneToOne
@OneToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "bulk_order_id", unique = true)
private BulkOrder bulkOrder;
```

**问题：** 这是一个双向 `@OneToOne` 关系，但 `BulkOrder` 侧仅使用 ID 字段，导致:
- 无法通过 `bulkOrder.getProductionSchedule()` 直接访问排产信息
- 需要在 Service 层手动查询关联
- 数据一致性无法通过 JPA 保证

## 待重构字段清单

### 1. BulkOrder 聚合

| 字段 | 类型 | 建议关系 | 对应实体 | 优先级 |
|------|------|----------|----------|--------|
| `productionScheduleId` | Long | @OneToOne | ProductionSchedule | **高** |
| `technicId` | Long | @ManyToOne | BulkTechnic | 中 |
| `deptId` | Long | 保持现状 | - | 低 (简单值) |

### 2. BulkShipment 聚合

| 字段 | 类型 | 建议关系 | 对应实体 | 优先级 |
|------|------|----------|----------|--------|
| `productionScheduleId` | Long | @ManyToOne | ProductionSchedule | **高** |
| `deliveryRequestId` | Long | @ManyToOne | DeliveryRequest | 中 |
| `deliveryBookingId` | Long | @ManyToOne | DeliveryBooking | 中 |
| `cusExpRequestId` | Long | @ManyToOne | CusExpRequest | 中 |
| `cusExpDecId` | Long | @ManyToOne | CusExpDec | 低 |

### 3. ProductionMaterialReturn 聚合

| 字段 | 类型 | 建议关系 | 对应实体 | 优先级 |
|------|------|----------|----------|--------|
| `bulkOrderId` | Long | @ManyToOne | BulkOrder | **高** |
| `productionScheduleId` | Long | @ManyToOne | ProductionSchedule | **高** |

### 4. InventoryLog (日志类，建议保持现状)

| 字段 | 类型 | 建议 | 原因 |
|------|------|------|------|
| `productionScheduleId` | Long | 保持 | 日志类数据，不需要关联查询 |
| `productionMaterialReturnId` | Long | 保持 | 日志类数据，不需要关联查询 |
| 其他大量 ID 字段 | Long | 保持 | 日志类数据，不需要关联查询 |

### 5. 财务 SettlementRequest 相关

| 字段 | 类型 | 建议关系 | 对应实体 | 优先级 |
|------|------|----------|----------|--------|
| `purchaseId` | Long | @ManyToOne | MaterialPurchase | 中 |
| `productionId` | Long | @ManyToOne | ProductionSchedule | 中 |
| `deliveryId` | Long | @ManyToOne | DeliveryRequest | 中 |

### 6. CusExpRequestGood

| 字段 | 类型 | 建议关系 | 对应实体 | 优先级 |
|------|------|----------|----------|--------|
| `bulkShipmentId` | Long | @ManyToOne | BulkShipment | **高** |

## 重构方案

### 方案一：双向@OneToOne (BulkOrder ↔ ProductionSchedule)

**适用场景：** 一对一关系，且需要频繁双向访问

**实施步骤：**

#### 1. 修改 BulkOrder 实体

```java
// 删除原有字段
// @Column(name = "production_schedule_id")
// private Long productionScheduleId;

// 新增实体关系
@OneToOne(fetch = FetchType.LAZY, mappedBy = "bulkOrder", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
private ProductionSchedule productionSchedule;

// 提供便捷方法
public Optional<ProductionSchedule> getProductionSchedule() {
    return Optional.ofNullable(this.productionSchedule);
}

public void setProductionSchedule(ProductionSchedule schedule) {
    if (schedule != null) {
        schedule.setBulkOrder(this);
    }
    this.productionSchedule = schedule;
}
```

#### 2. 修改 ProductionSchedule 实体

```java
// 保持现有关系，添加便捷方法
@OneToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "bulk_order_id", unique = true)
private BulkOrder bulkOrder;

// 添加删除关联的方法
public void clearBulkOrder() {
    if (this.bulkOrder != null) {
        this.bulkOrder.setProductionSchedule(null);
    }
    this.bulkOrder = null;
}
```

#### 3. 修改 BulkOrderRepository

```java
@EntityGraph(attributePaths = {
    BulkOrder.Fields.quotation,
    BulkOrder.Fields.customer,
    BulkOrder.Fields.takingFactory,
    BulkOrder.Fields.budget,
    BulkOrder.Fields.budgetItem,
    BulkOrder.Fields.bom,
    BulkOrder.Fields.style,
    BulkOrder.Fields.productionSchedule  // 新增
})
Page<BulkOrder> findAll(@Nullable Specification<BulkOrder> spec, @NotNull Pageable pageable);
```

#### 4. 修改 BulkOrderConverter

```java
private void enrichId(BulkOrder bulkOrder, BulkOrderDto dto) {
    dto.setCustomerId(bulkOrder.getCustomer() != null ? bulkOrder.getCustomer().getId() : null);
    dto.setBomId(bulkOrder.getBom() != null ? bulkOrder.getBom().getId() : null);
    dto.setTakingFactoryId(bulkOrder.getTakingFactory() != null ? bulkOrder.getTakingFactory().getId() : null);
    dto.setTakingFactory(Optional.ofNullable(bulkOrder.getTakingFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null));
    dto.setQuotationId(bulkOrder.getQuotation() != null ? bulkOrder.getQuotation().getId() : null);
    dto.setStyleId(bulkOrder.getStyle() != null ? bulkOrder.getStyle().getId() : null);
    // 新增
    dto.setProductionScheduleId(bulkOrder.getProductionSchedule().map(ProductionSchedule::getId).orElse(null));
}
```

#### 5. 数据库迁移脚本

```sql
-- 添加外键约束
ALTER TABLE bulk_order 
ADD CONSTRAINT FK_bulk_order_production_schedule 
FOREIGN KEY (production_schedule_id) 
REFERENCES production_schedule(id);
```

### 方案二：单向@ManyToOne (BulkShipment → ProductionSchedule)

**适用场景：** 多对一关系，只需要从多的一端访问一的一端

**实施步骤：**

#### 1. 修改 BulkShipment 实体

```java
// 删除原有字段
// @Column(name = "production_schedule_id")
// private Long productionScheduleId;

// 新增实体关系
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "production_schedule_id", foreignKey = @ForeignKey(name = "FK_bulk_shipment_production_schedule"))
private ProductionSchedule productionSchedule;

// 提供便捷方法
public Long getProductionScheduleId() {
    return this.productionSchedule != null ? this.productionSchedule.getId() : null;
}

// 保留 setter 用于兼容
public void setProductionScheduleId(Long id) {
    if (id == null) {
        this.productionSchedule = null;
    } else {
        // 需要通过 Repository 加载实体
        throw new UnsupportedOperationException("请使用 setProductionSchedule(ProductionSchedule)");
    }
}
```

#### 2. 修改 BulkShipmentRepository

```java
// 修改查询方法
@Query("select coalesce(sum(b.shipQuantity), 0) from BulkShipment b where b.productionSchedule.id = :scheduleId and b.status = :status")
Integer sumQuantityByProductionScheduleIdAndStatus(@Param("scheduleId") Long scheduleId, @Param("status") BulkShipmentStatus status);

@Query("select count(b) > 0 from BulkShipment b where b.productionSchedule.id = ?1 and b.status = ?2 and b.isFinal = true")
boolean existsByProductionScheduleIdAndStatus(Long productionScheduleId, BulkShipmentStatus status);
```

### 方案三：保持现状 (仅添加 getter 兼容)

**适用场景：** 日志类数据、不频繁查询的关联、性能敏感场景

对于 `InventoryLog` 等日志类实体，建议保持 ID 字段，因为:
1. 日志数据量大，关联查询性能差
2. 通常只需要读取，不需要级联操作
3. 历史数据不需要随关联实体变化

## 实施优先级

### 第一阶段 (高优先级)

1. ✅ **BulkOrder ↔ ProductionSchedule** - 双向@OneToOne
2. ✅ **BulkShipment → ProductionSchedule** - 单向@ManyToOne
3. ✅ **ProductionMaterialReturn → BulkOrder/ProductionSchedule** - 单向@ManyToOne

### 第二阶段 (中优先级)

4. BulkOrder → BulkTechnic
5. BulkShipment → DeliveryRequest/DeliveryBooking/CusExpRequest
6. SettlementRequest → 各关联实体

### 第三阶段 (低优先级)

7. CusExpRequestGood → BulkShipment
8. 其他财务相关关联

## 风险评估

### 高风险点

1. **数据迁移** - 需要确保外键约束添加前数据一致性
2. **现有查询** - Repository 中的 JPQL 查询需要修改
3. **前端兼容** - DTO 中的 ID 字段需要保持兼容
4. **序列化** - 避免循环引用导致的 JSON 序列化问题

### 缓解措施

1. 先添加 `@OneToOne`/`@ManyToOne` 关系，保留原有 ID getter 方法
2. 使用 `@JsonIgnore` 或 `@JsonManagedReference`/`@JsonBackReference` 处理循环引用
3. 分阶段实施，每个阶段充分测试
4. 保留原有的 `setXxxId` 方法用于兼容旧代码

## 最佳实践建议

### 1. 何时使用实体关系

✅ **应该使用：**
- 频繁访问关联实体的场景
- 需要级联保存/删除的场景
- 需要使用 `@EntityGraph` 优化查询的场景
- 业务上强关联的聚合间关系

❌ **不应该使用：**
- 日志类、审计类数据
- 历史快照数据
- 关联关系不确定的场景
- 性能敏感且关联不必要的高频查询

### 2. 关系选择指南

| 场景 | 推荐关系 | 示例 |
|------|----------|------|
| 一对一，双向访问 | @OneToOne (双向) | BulkOrder ↔ ProductionSchedule |
| 一对多，从多访问一 | @ManyToOne (单向) | BulkShipment → ProductionSchedule |
| 一对多，从一访问多 | @OneToMany (单向) | BulkOrder → BulkOrderItem |
| 一对一，延迟加载 | @OneToOne(fetch=LAZY) | 所有@OneToOne 都应 LAZY |

### 3. 代码约定

```java
// 1. 所有关联都应使用 LAZY 加载
@ManyToOne(fetch = FetchType.LAZY)

// 2. @OneToOne 必须指定 mappedBy 或 joinColumn
@OneToOne(mappedBy = "bulkOrder", fetch = FetchType.LAZY)

// 3. 外键约束必须显式命名
@JoinColumn(name = "production_schedule_id", foreignKey = @ForeignKey(name = "FK_bulk_order_production_schedule"))

// 4. 提供便捷的 ID getter 用于兼容
public Long getProductionScheduleId() {
    return this.productionSchedule != null ? this.productionSchedule.getId() : null;
}

// 5. 在 domain root 中实现 tidy 方法处理关联
@PrePersist
@PreUpdate
public void tidy() {
    // 处理关联逻辑
}
```

## 迁移脚本模板

```sql
-- 1. 添加外键约束
ALTER TABLE bulk_order 
ADD CONSTRAINT FK_bulk_order_production_schedule 
FOREIGN KEY (production_schedule_id) 
REFERENCES production_schedule(id)
ON DELETE SET NULL;

-- 2. 添加索引 (可选，提升查询性能)
CREATE INDEX idx_bulk_order_production_schedule_id 
ON bulk_order(production_schedule_id);

-- 3. 验证数据一致性
SELECT bo.id, bo.production_schedule_id 
FROM bulk_order bo
LEFT JOIN production_schedule ps ON bo.production_schedule_id = ps.id
WHERE ps.id IS NULL AND bo.production_schedule_id IS NOT NULL;
```

## 总结

将 ID 字段重构为实体关系是提升代码质量和可维护性的重要手段。建议按优先级分阶段实施，每个阶段都要:

1. 修改实体类
2. 修改 Repository
3. 修改 Converter
4. 添加数据库约束
5. 充分测试

通过本方案的实施，可以显著提升系统的类型安全性和代码可维护性。
