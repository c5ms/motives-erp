# Quantity 值对象设计方案

---

## 一、设计思路

### 1.1 参考 Money 值对象设计

| 值对象 | 组成 | 说明 |
|--------|------|------|
| **Money** | currency + amount | 币种 + 金额，封装汇率转换 |
| **Quantity** | purchaseQty + baseQty + conversionRate | 采购数量 + 基本数量 + 换算率 |

### 1.2 核心思想

1. **同时存储采购单位数量和基本单位数量**
2. **换算率冗余存储**（从物料复制，保持实体独立）
3. **提供换算方法**，确保数据一致性
4. **静态工厂方法**创建，自动计算关联数量

---

## 二、Quantity 值对象设计

### 2.1 类定义

```java
package com.motiveschina.erp.domain.shared;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 数量值对象。
 * <p>
 * 封装采购单位数量和基本单位数量，确保两者通过换算率保持一致。
 * </p>
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class Quantity {

    /**
     * 换算率（冗余存储，保持实体独立）
     * 公式：baseQty = purchaseQty × conversionRate
     */
    @Column(name = "conversion_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal conversionRate = BigDecimal.ONE;

    /**
     * 采购单位数量（主数量，用于金额计算）
     */
    @Column(name = "purchase_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseQty = BigDecimal.ZERO;

    /**
     * 基本单位数量（换算数量，用于生产消耗）
     * 公式：baseQty = purchaseQty × conversionRate
     */
    @Column(name = "base_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal baseQty = BigDecimal.ZERO;

    // ====== 静态工厂方法 ======

    /**
     * 创建零数量
     */
    public static Quantity zero() {
        return new Quantity();
    }

    /**
     * 从采购单位数量创建（自动计算基本单位数量）
     * 
     * @param purchaseQty 采购单位数量
     * @param conversionRate 换算率
     * @return Quantity 值对象
     */
    public static Quantity fromPurchase(BigDecimal purchaseQty, BigDecimal conversionRate) {
        Quantity qty = new Quantity();
        qty.setConversionRate(conversionRate != null ? conversionRate : BigDecimal.ONE);
        qty.setPurchaseQty(purchaseQty != null ? purchaseQty : BigDecimal.ZERO);
        qty.calculateBaseQty();
        return qty;
    }

    /**
     * 从基本单位数量创建（自动计算采购单位数量）
     * 
     * @param baseQty 基本单位数量
     * @param conversionRate 换算率
     * @return Quantity 值对象
     */
    public static Quantity fromBase(BigDecimal baseQty, BigDecimal conversionRate) {
        Quantity qty = new Quantity();
        qty.setConversionRate(conversionRate != null ? conversionRate : BigDecimal.ONE);
        qty.setBaseQty(baseQty != null ? baseQty : BigDecimal.ZERO);
        qty.calculatePurchaseQty();
        return qty;
    }

    /**
     * 直接创建（同时设置两个数量）
     */
    public static Quantity of(BigDecimal purchaseQty, BigDecimal baseQty, BigDecimal conversionRate) {
        Quantity qty = new Quantity();
        qty.setConversionRate(conversionRate != null ? conversionRate : BigDecimal.ONE);
        qty.setPurchaseQty(purchaseQty != null ? purchaseQty : BigDecimal.ZERO);
        qty.setBaseQty(baseQty != null ? baseQty : BigDecimal.ZERO);
        return qty;
    }

    // ====== 计算方法 ======

    /**
     * 计算基本单位数量
     * 公式：baseQty = purchaseQty × conversionRate
     */
    public void calculateBaseQty() {
        this.baseQty = NumberUtil.mul(this.purchaseQty, this.conversionRate)
            .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 计算采购单位数量
     * 公式：purchaseQty = baseQty / conversionRate
     */
    public void calculatePurchaseQty() {
        if (this.conversionRate.compareTo(BigDecimal.ZERO) <= 0) {
            this.purchaseQty = BigDecimal.ZERO;
            return;
        }
        this.purchaseQty = this.baseQty.divide(this.conversionRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }

    // ====== 判断方法 ======

    public boolean isZero() {
        return purchaseQty == null || purchaseQty.compareTo(BigDecimal.ZERO) == 0;
    }

    public boolean isPositive() {
        return purchaseQty != null && purchaseQty.compareTo(BigDecimal.ZERO) > 0;
    }

    // ====== 值对象特性 ======

    /**
     * 设置采购单位数量（自动计算基本单位）
     */
    public Quantity withPurchaseQty(BigDecimal newPurchaseQty) {
        return fromPurchase(newPurchaseQty, this.conversionRate);
    }

    /**
     * 设置基本单位数量（自动计算采购单位）
     */
    public Quantity withBaseQty(BigDecimal newBaseQty) {
        return fromBase(newBaseQty, this.conversionRate);
    }

    /**
     * 设置换算率（重新计算基本单位）
     */
    public Quantity withConversionRate(BigDecimal newRate) {
        return fromPurchase(this.purchaseQty, newRate);
    }
}
```

---

## 三、应用示例

### 3.1 收料条目应用 Quantity

```java
@Entity
@Table(name = "material_purchase_receipt_item")
public class MaterialPurchaseReceiptItem extends AbstractDomainRoot {

    /**
     * 收料数量值对象
     * 包含：purchaseQty（采购单位）+ baseQty（基本单位）+ conversionRate
     */
    @Embedded
    private Quantity quantity = Quantity.zero();

    // 便捷访问方法 - 采购单位数量
    public BigDecimal getReceiveQty() {
        return quantity.getPurchaseQty();
    }

    // 便捷访问方法 - 基本单位数量
    public BigDecimal getBaseReceiveQty() {
        return quantity.getBaseQty();
    }

    // 从基本单位数量创建（用户输入基本单位）
    public void setReceiveQtyFromBase(BigDecimal baseQty, Material material) {
        this.quantity = Quantity.fromBase(baseQty, material.getConversionRate());
    }

    // 从采购单位数量创建
    public void setReceiveQtyFromPurchase(BigDecimal purchaseQty, Material material) {
        this.quantity = Quantity.fromPurchase(purchaseQty, material.getConversionRate());
    }
}
```

---

### 3.2 物料出运应用 Quantity

```java
@Entity
@Table(name = "material_purchase_shipment")
public class MaterialPurchaseShipment extends AbstractDomainRoot {

    /**
     * 出运数量值对象
     */
    @Embedded
    private Quantity shipQuantity = Quantity.zero();

    /**
     * 计算报关金额
     * 公式：总金额 = 报关单价 × 采购单位数量
     */
    public void calculateTotalAmount(BigDecimal customsUnitPrice) {
        this.totalAmount = NumberUtil.mul(customsUnitPrice, shipQuantity.getPurchaseQty());
    }
}
```

---

### 3.3 大货物料成本应用 Quantity

```java
@Entity
@Table(name = "bulk_material_cost")
public class BulkMaterialCost extends AbstractDomainRoot {

    /**
     * 成本数量值对象
     * ledgerQty → purchaseQty（台帐数量，采购单位）
     * consumeQty → baseQty（消耗数量，基本单位）
     */
    @Embedded
    private Quantity quantity = Quantity.zero();

    /**
     * 计算成本金额
     * 公式：总成本额 = 台帐数量（采购单位） × 开票单价
     */
    public void calculateAmount(BigDecimal invoiceUnitPrice) {
        this.consumeAmount = NumberUtil.mul(quantity.getPurchaseQty(), invoiceUnitPrice);
    }
}
```

---

### 3.4 采购合同条目（部分改造）

```java
@Entity
@Table(name = "material_purchase_contract_entry")
public class MaterialPurchaseContractEntry extends AbstractDomainRoot {

    // 采购数量（保持 BigDecimal，来自采购计划汇总）
    @Column(name = "purchase_qty")
    private BigDecimal purchaseQty = BigDecimal.ZERO;

    // 已结算数量值对象（新增 baseQty）
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "purchaseQty", column = @Column(name = "settled_qty")),
        @AttributeOverride(name = "baseQty", column = @Column(name = "settled_base_qty")),
        @AttributeOverride(name = "conversionRate", column = @Column(name = "settled_conversion_rate"))
    })
    private Quantity settledQuantity = Quantity.zero();

    // 根据收料条目更新汇总字段
    public void update(List<MaterialPurchaseReceiptItem> items) {
        BigDecimal totalPurchaseQty = BigDecimal.ZERO;
        BigDecimal totalBaseQty = BigDecimal.ZERO;
        BigDecimal rate = BigDecimal.ONE;

        for (var item : items) {
            totalPurchaseQty = NumberUtil.add(totalPurchaseQty, item.getQuantity().getPurchaseQty());
            totalBaseQty = NumberUtil.add(totalBaseQty, item.getQuantity().getBaseQty());
            rate = item.getQuantity().getConversionRate();
        }

        this.settledQuantity = Quantity.of(totalPurchaseQty, totalBaseQty, rate);
    }
}
```

---

## 四、适用范围分析

### 4.1 完全适合（直接引入 Quantity）

| 实体 | 当前字段 | 改造后 | 说明 |
|-----|---------|-------|------|
| MaterialPurchaseReceiptItem | receiveQty + settledQty + dispatchQty | quantity: Quantity | 合并多个数量字段 |
| MaterialPurchaseShipment | shipQuantity | shipQuantity: Quantity | 单数量字段，添加 baseQty |
| BulkMaterialCost | ledgerQty + consumeQty | quantity: Quantity | 已正确区分，封装为值对象 |

---

### 4.2 部分适合（使用 @AttributeOverrides）

| 实体 | 主数量 Quantity | 其他字段 BigDecimal |
|-----|----------------|-------------------|
| MaterialPurchaseContractEntry | settledQuantity: Quantity | purchaseQty（保持 BigDecimal） |
| ProductionMaterialRequest | receivedQuantity: Quantity | purchaseDemandQty + productionDemandQty（保持 BigDecimal） |

---

### 4.3 不适合（保持现状）

| 实体 | 原因 | 保持现状 |
|-----|------|---------|
| MaterialPurchaseSchedule | effectiveQty 是计算值 | purchaseQty: BigDecimal + effectiveQty: BigDecimal |
| DeliveryRequest | 汇总字段，无单位转换 | totalGrossWeight + totalVolume 等 |

---

## 五、数据库迁移

### 5.1 收料条目迁移

```sql
-- 添加 base_qty 和 conversion_rate 字段
ALTER TABLE material_purchase_receipt_item 
ADD COLUMN base_qty DECIMAL(18,8) DEFAULT 0 COMMENT '基本单位数量',
ADD COLUMN conversion_rate DECIMAL(18,8) DEFAULT 1 COMMENT '换算率';

-- 数据迁移（分步骤）
-- Step 1: 备份原有数据到 base_qty
UPDATE material_purchase_receipt_item r
JOIN sys_material m ON r.material_id = m.id
SET r.base_qty = r.receive_qty,           -- 原值是基本单位
    r.conversion_rate = m.conversion_rate;

-- Step 2: 反向换算 purchase_qty
UPDATE material_purchase_receipt_item r
SET r.receive_qty = ROUND(r.base_qty / r.conversion_rate, 8);

-- 同时更新 dispatch_qty 和 expected_qty
UPDATE material_purchase_receipt_item r
SET r.dispatch_qty = ROUND(r.dispatch_qty / r.conversion_rate, 8),
    r.expected_qty = ROUND(r.expected_qty / r.conversion_rate, 8);
```

---

### 5.2 物料出运迁移

```sql
-- 添加 base_qty 和 conversion_rate 字段
ALTER TABLE material_purchase_shipment 
ADD COLUMN base_qty DECIMAL(18,8) DEFAULT 0 COMMENT '基本单位数量',
ADD COLUMN conversion_rate DECIMAL(18,8) DEFAULT 1 COMMENT '换算率';

-- 数据迁移
UPDATE material_purchase_shipment s
JOIN sys_material m ON s.material_id = m.id
SET s.base_qty = s.ship_quantity,         -- 原值是基本单位
    s.conversion_rate = m.conversion_rate;

UPDATE material_purchase_shipment s
SET s.ship_quantity = ROUND(s.base_qty / s.conversion_rate, 8);
```

---

### 5.3 合同条目迁移

```sql
-- 添加 settled_base_qty 和 settled_conversion_rate 字段
ALTER TABLE material_purchase_contract_entry 
ADD COLUMN settled_base_qty DECIMAL(18,8) DEFAULT 0 COMMENT '已结算基本单位数量',
ADD COLUMN settled_conversion_rate DECIMAL(18,8) DEFAULT 1 COMMENT '已结算换算率';

-- 数据迁移
UPDATE material_purchase_contract_entry e
JOIN sys_material m ON e.material_id = m.id
SET e.settled_base_qty = e.settled_qty,    -- 原值是基本单位
    e.settled_conversion_rate = m.conversion_rate;

UPDATE material_purchase_contract_entry e
SET e.settled_qty = ROUND(e.settled_base_qty / e.settled_conversion_rate, 8);
```

---

## 六、JPA 查询注意点

### 6.1 查询穿透规则

```java
// ❌ 错误：JPQL 无法直接访问值对象属性
SELECT r FROM MaterialPurchaseReceiptItem r WHERE r.quantity.purchaseQty > 100

// ✅ 正确：穿透到字段名（@Embedded 映射到同一表）
SELECT r FROM MaterialPurchaseReceiptItem r WHERE r.purchase_qty > 100
SELECT r FROM MaterialPurchaseReceiptItem r WHERE r.base_qty > 1000
SELECT r FROM MaterialPurchaseReceiptItem r WHERE r.conversion_rate = 100
```

---

### 6.2 @AttributeOverrides 多 Quantity 场景

```java
@Entity
public class MaterialPurchaseContractEntry {

    // 第一个 Quantity：使用默认字段名
    @Embedded
    private Quantity quantity = Quantity.zero();  // purchase_qty + base_qty + conversion_rate

    // 第二个 Quantity：使用别名
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "purchaseQty", column = @Column(name = "settled_qty")),
        @AttributeOverride(name = "baseQty", column = @Column(name = "settled_base_qty")),
        @AttributeOverride(name = "conversionRate", column = @Column(name = "settled_conversion_rate"))
    })
    private Quantity settledQuantity = Quantity.zero();
}

// 查询示例
SELECT e FROM MaterialPurchaseContractEntry e WHERE e.purchase_qty > 100       // quantity.purchaseQty
SELECT e FROM MaterialPurchaseContractEntry e WHERE e.settled_qty > 50         // settledQuantity.purchaseQty
SELECT e FROM MaterialPurchaseContractEntry e WHERE e.settled_base_qty > 5000  // settledQuantity.baseQty
```

---

## 七、实施任务

### 后端任务

- [ ] 1.1 [新增] Quantity.java（domain/shared）—— 数量值对象定义
- [ ] 1.2 [修改] MaterialPurchaseReceiptItem.java（domain/material/receive）—— 引入 Quantity 值对象
- [ ] 1.3 [修改] MaterialPurchaseShipment.java（domain/material/purchase）—— 引入 Quantity 值对象
- [ ] 1.4 [修改] BulkMaterialCost.java（domain/bulk/cost）—— 引入 Quantity 值对象
- [ ] 1.5 [修改] MaterialPurchaseContractEntry.java（domain/material/purchase）—— settledQuantity 使用 Quantity
- [ ] 1.6 [修改] MaterialPurchaseReceiptService.java（application/service）—— 使用 Quantity.fromBase() 创建
- [ ] 1.7 [修改] MaterialPurchaseReceiptConverter.java（application/converter）—— DTO 转换适配
- [ ] 1.8 [修改] MaterialPurchaseContractConverter.java（application/converter）—— DTO 转换适配

### 前端任务

- [ ] 2.1 [修改] MaterialPrepareReceiptDialog.vue（view/domain/material）—— 显示基本单位，API传递基本单位数量
- [ ] 2.2 [修改] MaterialPurchaseReceiptAddDialog.vue（view/domain/material）—— 显示基本单位
- [ ] 2.3 [新增] QuantityDto.ts（model 目录）—— DTO 定义，包含 purchaseQty + baseQty + conversionRate
- [ ] 2.4 [修改] MaterialPurchaseReceiptItemDto.ts —— 更新数量字段为 QuantityDto

### 数据库迁移任务

- [ ] 3.1 [SQL] 收料条目添加 base_qty + conversion_rate 字段
- [ ] 3.2 [SQL] 物料出运添加 base_qty + conversion_rate 字段
- [ ] 3.3 [SQL] 合同条目添加 settled_base_qty + settled_conversion_rate 字段
- [ ] 3.4 [SQL] 数据迁移：原 receiveQty → base_qty，反向换算 purchaseQty

### 验证任务

- [ ] 4.1 后端编译验证（./mvnw test）
- [ ] 4.2 前端类型验证（npm run typecheck）
- [ ] 4.3 数据验证：确认换算正确

---

## 八、注意事项

| 注意点 | 说明 |
|-----|------|
| **冗余换算率** | 创建时从物料复制 conversionRate，保持实体独立 |
| **旧数据迁移** | receiveQty 实际是基本单位，需反向换算为采购单位 |
| **金额计算** | 单价 × purchaseQty（采购单位数量） |
| **消耗计算** | 使用 baseQty（基本单位数量） |
| **JPQL 查询** | 用字段名 purchase_qty、base_qty，不用 quantity.purchaseQty |
| **静态工厂** | 用 Quantity.fromBase() 或 Quantity.fromPurchase() 创建，不用 new Quantity() |

---

## 九、总结

| 维度 | 说明 |
|-----|------|
| **设计参考** | Money 值对象方案 |
| **值对象组成** | purchaseQty + baseQty + conversionRate |
| **适用范围** | 收料条目、物料出运、物料成本、合同条目结算数量 |
| **核心收益** | 单位明确、数据独立、换算自动化 |
| **代价** | 添加 base_qty + conversion_rate 字段，数据迁移 |