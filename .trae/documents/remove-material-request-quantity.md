# 删除 MaterialRequestQuantity 类计划

## 目标

将 `MaterialRequestQuantity` 值对象的属性直接设计到 `MaterialRequest` 实体中，删除 `MaterialRequestQuantity` 类。

## 影响范围

| 文件 | 修改内容 |
|------|---------|
| MaterialRequest.java | 删除 @Embedded 字段，新增 4 个直接字段，重写业务方法 |
| MaterialRequestQuantity.java | 删除整个类 |
| MaterialRequestConverter.java | 直接从 MaterialRequest 读取字段 |
| MaterialRequestDto.java | 删除 MaterialRequestQuantity 的 import |

## 实施步骤

### Step 1: 修改 MaterialRequest 实体

1. 删除 `@Embedded MaterialRequestQuantity quantity` 字段
2. 新增 4 个直接字段：
   - `demandQty` - 需求量
   - `purchaseQty` - 采购量
   - `transferQty` - 调拨量
   - `pendingQty` - 待获取量
3. 重写业务方法：
   - `isEmpty()` - 直接判断 `demandQty`
   - `hasPurchaseAny()` - 直接判断 `purchaseQty`
   - `tidy()` - 直接计算 `pendingQty`
   - `updatePurchaseQty()` - 直接更新字段
   - `updateTransferQty()` - 直接更新字段

### Step 2: 修改 MaterialRequestConverter

1. 删除 `var qty = plan.getQuantity()` 相关代码
2. 直接从 MaterialRequest 读取字段

### Step 3: 删除 MaterialRequestQuantity 类

### Step 4: 清理 MaterialRequestDto 的 import

### Step 5: 验证

- 运行 `./mvnw compile` 确保编译通过
- 运行 `./mvnw test` 确保测试通过

## 代码变更预览

### MaterialRequest.java 变更

```java
// 删除
@Embedded
@NonNull
private MaterialRequestQuantity quantity = MaterialRequestQuantity.empty();

// 新增
@Column(name = "demand_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
private BigDecimal demandQty = BigDecimal.ZERO;

@Column(name = "purchase_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
private BigDecimal purchaseQty = BigDecimal.ZERO;

@Column(name = "transfer_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
private BigDecimal transferQty = BigDecimal.ZERO;

@Column(name = "pending_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
private BigDecimal pendingQty = BigDecimal.ZERO;
```

### 业务方法重写

```java
public boolean isEmpty() {
    return (this.demandQty == null || this.demandQty.compareTo(BigDecimal.ZERO) <= 0) 
        || CollectionUtils.isEmpty(this.items);
}

public boolean hasPurchaseAny() {
    return this.purchaseQty != null && this.purchaseQty.compareTo(BigDecimal.ZERO) > 0;
}

public void tidy() {
    // ... 计算逻辑
    this.demandQty = demandQty;
    this.pendingQty = demandQty.subtract(this.purchaseQty).subtract(this.transferQty);
    if (this.pendingQty.compareTo(BigDecimal.ZERO) < 0) {
        this.pendingQty = BigDecimal.ZERO;
    }
}
```

## 风险评估

- **低风险**：只是将嵌入式值对象展开为直接字段，数据库结构不变
- **影响范围小**：只有 4 个文件需要修改
