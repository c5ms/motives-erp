# ShipmentBooking 字段修复计划

## 问题分析

在之前的实施中，错误地删除了以下字段：

| 字段 | 错误原因 | 正确处理 |
|------|----------|----------|
| `consigneeType` | 误删 | 保留，在收货方信息面板显示 |
| `consigneeCustomer` | 误删 | 保留，在收货方信息面板显示 |
| `consigneeFactory` | 误删 | 保留，在收货方信息面板显示 |
| `totalEstimatedQty/Weight/Volume` | 误删 | 保留，不在表单显示，在 HeroHeader 统计信息显示 |
| `totalActualQty/Weight/Volume` | 误删 | 保留，不在表单显示，在 HeroHeader 统计信息显示 |

## 修复步骤

### 后端修复

#### 1. ShipmentBooking.java 恢复字段 ✅

```java
// 收货方类型
@Enumerated(EnumType.STRING)
@Column(name = "consignee_type", length = 20)
private ConsigneeType consigneeType;

// 收货方客户
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "consignee_customer_id")
private Customer consigneeCustomer;

// 收货方工厂
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "consignee_factory_id")
private Factory consigneeFactory;

// 预估汇总（从关联出运单汇总）
@Column(name = "total_estimated_qty")
private Integer totalEstimatedQty;

@Column(name = "total_estimated_weight")
private BigDecimal totalEstimatedWeight;

@Column(name = "total_estimated_volume")
private BigDecimal totalEstimatedVolume;

// 实际汇总（从关联出运单汇总）
@Column(name = "total_actual_qty")
private Integer totalActualQty;

@Column(name = "total_actual_weight")
private BigDecimal totalActualWeight;

@Column(name = "total_actual_volume")
private BigDecimal totalActualVolume;
```

#### 2. ShipmentBookingDto.java 恢复字段 ✅

```java
// 收货方信息
@Schema(description = "收货方类型")
private ConsigneeType consigneeType;

@Schema(description = "收货方客户ID")
private Long consigneeCustomerId;

@Schema(description = "收货方客户")
private CustomerVo consigneeCustomerVo;

@Schema(description = "收货方工厂ID")
private Long consigneeFactoryId;

@Schema(description = "收货方工厂")
private FactoryVo consigneeFactoryVo;

// 预估汇总
@Schema(description = "预估总数量", accessMode = Schema.AccessMode.READ_ONLY)
private Integer totalEstimatedQty;

@Schema(description = "预估总重量", accessMode = Schema.AccessMode.READ_ONLY)
private BigDecimal totalEstimatedWeight;

@Schema(description = "预估总体积", accessMode = Schema.AccessMode.READ_ONLY)
private BigDecimal totalEstimatedVolume;

// 实际汇总
@Schema(description = "实际总数量", accessMode = Schema.AccessMode.READ_ONLY)
private Integer totalActualQty;

@Schema(description = "实际总重量", accessMode = Schema.AccessMode.READ_ONLY)
private BigDecimal totalActualWeight;

@Schema(description = "实际总体积", accessMode = Schema.AccessMode.READ_ONLY)
private BigDecimal totalActualVolume;
```

#### 3. ShipmentBookingConverter.java 恢复转换 ✅

```java
// 收货方转换
dto.setConsigneeType(entity.getConsigneeType());
dto.setConsigneeCustomerId(Optional.ofNullable(entity.getConsigneeCustomer())
    .map(DomainRoot::getId).orElse(null));
dto.setConsigneeCustomerVo(Optional.ofNullable(entity.getConsigneeCustomer())
    .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
dto.setConsigneeFactoryId(Optional.ofNullable(entity.getConsigneeFactory())
    .map(DomainRoot::getId).orElse(null));
dto.setConsigneeFactoryVo(Optional.ofNullable(entity.getConsigneeFactory())
    .map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));

// 汇总转换
dto.setTotalEstimatedQty(entity.getTotalEstimatedQty());
dto.setTotalEstimatedWeight(entity.getTotalEstimatedWeight());
dto.setTotalEstimatedVolume(entity.getTotalEstimatedVolume());
dto.setTotalActualQty(entity.getTotalActualQty());
dto.setTotalActualWeight(entity.getTotalActualWeight());
dto.setTotalActualVolume(entity.getTotalActualVolume());
```

#### 4. ShipmentBookingService.java 恢复汇总逻辑 ✅

在 `linkShipmentOrders` 方法中，重新计算预估汇总：
```java
// 重新计算预估汇总
summarizeFromShipmentOrders(booking);
```

新增 `summarizeFromShipmentOrders` 方法：
```java
private void summarizeFromShipmentOrders(ShipmentBooking booking) {
    var orders = shipmentOrderRepository.findByBookingId(booking.getId());
    // 汇总预估和实际信息
    // ...
    shipmentBookingRepository.save(booking);
}
```

### 前端修复

#### 5. ShipmentBookingDto.ts 恢复字段 ✅

```typescript
// 收货方信息
consigneeType?: string;
consigneeCustomerId?: number;
consigneeCustomerVo?: Partial<CustomerDto>;
consigneeFactoryId?: number;
consigneeFactoryVo?: Partial<FactoryDto>;

// 预估汇总（只读）
totalEstimatedQty?: number;
totalEstimatedWeight?: number;
totalEstimatedVolume?: number;

// 实际汇总（只读）
totalActualQty?: number;
totalActualWeight?: number;
totalActualVolume?: number;
```

#### 6. ShipmentBookingEdit.vue 恢复收货方信息面板 ✅

收货方信息面板包含：
- 收货方类型下拉框（CUSTOMER/FACTORY）
- 根据类型显示收货客户或收货工厂选择器
- 收货人、收货人英文、收货人地址、通知方

#### 7. HeroHeader 统计信息显示 ✅

在详情页顶部 HeroHeader 中显示预估/实际汇总统计信息。

## 验证清单

- [x] ShipmentBooking 实体恢复收货方类型字段
- [x] ShipmentBooking 实体恢复预估/实际汇总字段
- [x] ShipmentBookingDto 恢复所有字段
- [x] ShipmentBookingConverter 恢复字段转换
- [x] ShipmentBookingService 恢复汇总计算逻辑
- [x] 前端 DTO 恢复字段
- [x] 收货方信息面板显示收货方类型选择
- [x] HeroHeader 显示预估/实际汇总统计
- [x] 后端编译通过
- [x] 前端类型检查通过
