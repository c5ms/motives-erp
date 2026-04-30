# Money 值对象封装方案

---

## 一、系统现状分析

### 1.1 金额字段统计

| 统计项 | 数量 | 说明 |
|-----|------|------|
| **amount 字段** | 110+ | `@Column(name = "amount", precision = 18, scale = 8)` |
| **currency 字段** | 36 | `@Column(name = "currency", length = 20)` |
| **price 字段** | 20+ | 单价字段（不适用 Money） |
| **已封装值对象** | 2 | ContractAmount、StockQty |

---

### 1.2 现有值对象示例

系统已有 @Embeddable 值对象风格：

```java
// ContractAmount - 合同金额（含税/不含税/税额）
@Embeddable
@Getter
@Setter
@EqualsAndHashCode
public class ContractAmount {
    @Column(name = "total_amount_with_tax", precision = DomainConstants.DECIMAL_PRECISION...)
    private BigDecimal totalAmountWithTax = BigDecimal.ZERO;
    
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION...)
    private BigDecimal totalAmount = BigDecimal.ZERO;
    
    @Column(name = "tax_amount", precision = DomainConstants.DECIMAL_PRECISION...)
    private BigDecimal taxAmount = BigDecimal.ZERO;
    
    public static ContractAmount empty() { return new ContractAmount(); }
    public static ContractAmount create(BigDecimal totalAmountWithTax, BigDecimal taxRate) { ... }
}

// StockQty - 库存数量（总数/可用/锁定）
@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class StockQty {
    @Column(name = "total_qty")
    private BigDecimal totalQty = BigDecimal.ZERO;
    
    @Column(name = "available_qty")
    private BigDecimal availableQty = BigDecimal.ZERO;
    
    @Column(name = "locked_qty")
    private BigDecimal lockedQty = BigDecimal.ZERO;
    
    public static StockQty of(BigDecimal totalQty) { ... }
    public static StockQty zero() { return new StockQty(); }
    public void lock(BigDecimal qty) { ... }
    public void unlock(BigDecimal qty) { ... }
}
```

---

### 1.3 金额场景分类

| 分类 | 特征 | 数量 | Money 适用性 |
|-----|------|------|-------------|
| **A: currency + amount 组合** | 同一实体有币种+金额 | 15 | ✅ 适合 |
| **B: 含税/不含税多金额** | amount + amountNet + amountGross | 3 | ⚠️ Money 封装原币，税务分离 |
| **C: 币种继承** | 无 currency，继承父数据币种 | 20+ | ⚠️ 需冗余存储 currency |
| **D: 多金额计算** | 同一实体多个金额字段 | 30+ | ❌ 主金额 Money，其他 BigDecimal |
| **E: USD 统一** | 已统一为 USD | 10+ | ❌ 币种固定，无需 Money |
| **F: 单价字段** | unitPrice、price | 20+ | ❌ 单价是"率"，不适用 Money |

---

## 二、当前设计问题

### 2.1 币种设计不一致

| 实体 | currency 字段 | 币种来源 | 问题 |
|-----|-------------|---------|------|
| **DeliveryBookingSettlement** | ✅ 有 | settlement.currency | 正确 |
| **MaterialPurchaseSettlement** | ❌ 无 | contract.currency | **不一致** |
| **ProductionSettlement** | ❌ 无 | contract.paymentCurrency | **不一致** |

**问题**：相同类型的结算单，币种存储方式不一致。

---

### 2.2 币种继承导致实体不独立

| 问题 | 说明 |
|-----|------|
| **查询依赖 JOIN** | 查询 MaterialPurchaseSettlement 的币种需 JOIN contract |
| **实体不完整** | 子数据缺少币种，无法独立表达"这是一笔钱" |
| **历史追溯困难** | 即使父数据币种变化，子数据应保持当时币种 |

**示例**：

```java
// 当前设计：查询需 JOIN
SELECT s, c.currency FROM MaterialPurchaseSettlement s 
JOIN s.contract c WHERE c.currency = 'USD'

// 子数据无法独立查询币种
MaterialPurchaseSettlement settlement = repository.findById(1L);
// settlement 没有 currency 字段，需通过 settlement.getContract().getCurrency() 获取
```

---

### 2.3 金额语义不清晰

| 问题 | 说明 |
|-----|------|
| **BigDecimal 无语义** | `BigDecimal amount` 无法表达"这是一笔钱" |
| **类型误用风险** | 可能把数量当金额、把单价当金额 |
| **汇率计算分散** | 汇率转换逻辑分散在各 Service/Manager |

---

### 2.4 税务处理分散

| 实体 | 税务字段 | 当前处理 |
|-----|---------|---------|
| **BulkShipmentCompanyCost** | amountRmbNet + amountRmbGross | 分离存储，计算逻辑分散 |
| **ContractAmount** | totalAmount + taxAmount | 已封装值对象 |

**问题**：税务计算逻辑分散，未统一封装。

---

## 三、改造方案

### 3.1 冗余币种设计（核心决策）

| 决策 | 说明 |
|-----|------|
| **子数据冗余存储 currency** | 创建时从父数据复制 currency，保持实体独立 |
| **统一设计风格** | 所有结算单、费用明细统一存储 currency |
| **Money 适用范围扩大** | 从 15 个场景扩大到 30+ 个场景 |

**收益**：

| 收益 | 说明 |
|-----|------|
| **实体独立** | 无需 JOIN 父数据，查询更简单 |
| **数据完整** | 子数据自成完整记录 |
| **历史追溯** | 即使父数据币种变化，子数据保持当时币种 |
| **Money 适用** | 所有金额场景都可封装 Money |

**代价**：

| 代价 | 说明 |
|-----|------|
| **数据冗余** | currency 字段重复存储（一个 VARCHAR(20) 字段） |
| **同步维护** | 创建时需从父数据复制 currency |

**结论**：收益远大于代价，采用冗余币种设计。

---

### 3.2 改造策略

| 范围 | 决策 | 说明 |
|-----|------|------|
| **新模型** | 直接引入 Money | ShipmentCostLedger / ShipmentProfitLedger |
| **已有 currency** | 直接引入 Money | BulkShipment、BulkOrder、DeliveryBooking 等 |
| **币种继承** | 先添加 currency，再引入 Money | MaterialPurchaseSettlement、ProductionSettlement 等 |
| **多金额计算** | 主金额 Money，其他 BigDecimal | BulkShipmentCost、MaterialLedger |
| **USD 统一** | 保持现状 | 币种固定，无需 Money |
| **单价字段** | 保持现状 | 单价是"率"，不适用 Money |

---

## 四、Money 适用范围

### 4.1 完全适合（直接引入）

| 实体 | 字段 | 数量 |
|-----|------|------|
| BulkShipment | currency + totalAmount | 1 |
| BulkOrder | currency + totalAmount | 1 |
| DeliveryBooking | currency + totalAmount | 1 |
| DeliveryBookingFee | currency + expectedAmount + actualAmount | 2 |
| DeliveryBookingFeeAllocation | currency + allocatedAmount | 1 |
| PaymentRequest | currency + totalAmount | 1 |
| OtherFee | currency + amount | 1 |
| BulkMaterialCost | currency + consumeAmount | 1 |
| BulkMaterialCostFreight | currency + allocatedAmountOriginal | 1 |
| BulkShipmentCostDetail | currency + amount | 1 |
| MaterialPurchaseSchedule | currency + purchaseAmount | 1 |
| MaterialPurchaseShipment | currency + totalAmount | 1 |
| ProductionSchedule | currency + productionAmount | 1 |
| **小计** | | **14** |

---

### 4.2 需添加 currency（先改造）

| 实体 | 当前设计 | 改造后 | 数量 |
|-----|---------|-------|------|
| MaterialPurchaseSettlement | 无 currency | 添加 currency + totalSettledAmount: Money | 3 |
| ProductionSettlement | 无 currency | 添加 currency + totalSettledAmount: Money | 3 |
| MaterialPurchaseSettlementFee | 无 currency | 添加 currency + amount: Money | 1 |
| ProductionSettlementFee | 无 currency | 添加 currency + amount: Money | 1 |
| DeliveryBookingSettlementFee | 无 currency | 添加 currency + expected/actualAmount: Money | 2 |
| MaterialPurchaseContractFee | 无 currency | 添加 currency + amount: Money | 1 |
| ProductionContractFee | 无 currency | 添加 currency + amount: Money | 1 |
| **小计** | | | **13** |

---

### 4.3 部分适合（主金额 Money）

| 实体 | 主金额 Money | 其他字段 BigDecimal |
|-----|-------------|-------------------|
| BulkShipmentCompanyCost | money: Money | amountUsd + amountRmbNet + amountRmbGross（税务分离） |
| PaymentRequest | totalAmount: Money | advanceOffsetTotalAmount + advanceConsumedAmount + advanceRemainingAmount |
| ProductionContract | contractAmount: ContractAmount（已封装） | extraAmount + advancePaymentAmount（保持 BigDecimal） |
| MaterialPurchaseContract | purchaseAmount: Money | extraAmount + advancePaymentAmount（保持 BigDecimal） |

---

### 4.4 不适合（保持现状）

| 实体 | 原因 | 保持现状 |
|-----|------|---------|
| MaterialLedger | 多金额（in/out/balance/invoiced） | 分离存储 |
| BulkShipmentCost | 多金额计算汇总 | 分离存储 |
| Invoice | 发票多金额（amount/tax/totalAmount） | 分离存储 |
| 单价字段 | unitPrice 是"率" | BigDecimal |

---

### 4.5 适用范围汇总

| 分类 | 数量 | 说明 |
|-----|------|------|
| **完全适合** | 14 | 直接引入 Money |
| **需添加 currency** | 13 | 先改造，再引入 Money |
| **部分适合** | 4 | 主金额 Money，其他 BigDecimal |
| **不适合** | 20+ | 保持现状 |
| **总计** | **31** | Money 适用场景 |

---

## 五、Money 值对象设计

### 5.1 类定义

```java
package com.motiveschina.erp.domain.shared;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class Money {

    @Column(name = "currency", length = 20)
    private String currency;

    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount = BigDecimal.ZERO;

    // ====== 静态工厂方法 ======

    public static Money zero() {
        return new Money();
    }

    public static Money of(String currency, BigDecimal amount) {
        Money money = new Money();
        money.setCurrency(currency);
        money.setAmount(amount != null ? amount : BigDecimal.ZERO);
        return money;
    }

    public static Money of(String currency, double amount) {
        return of(currency, BigDecimal.valueOf(amount));
    }

    // ====== 判断方法 ======

    public boolean isZero() {
        return amount == null || amount.compareTo(BigDecimal.ZERO) == 0;
    }

    public boolean isPositive() {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isNegative() {
        return amount != null && amount.compareTo(BigDecimal.ZERO) < 0;
    }

    // ====== 值对象特性 ======

    public Money withAmount(BigDecimal newAmount) {
        return Money.of(this.currency, newAmount);
    }

    public Money withCurrency(String newCurrency) {
        return Money.of(newCurrency, this.amount);
    }

    // ====== 汇率转换 ======

    /**
     * 汇率转换：原币转美元
     * 
     * 公式：amountUsd = amount ÷ rate
     * 
     * @param rate 汇率（如 CNY->USD: 7.2）
     * @return 美元金额
     */
    public BigDecimal toUsd(BigDecimal rate) {
        if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("汇率无效");
        }
        if (isZero()) {
            return BigDecimal.ZERO;
        }
        return amount.divide(rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 人民币扣税转美元（财务专用）
     * 
     * 公式：amountUsd = amount ÷ (1 + taxRate/100) ÷ rate
     * 
     * @param rate 汇率
     * @param taxRate 税率（如13表示13%）
     * @return 美元不含税金额
     */
    public BigDecimal toUsdWithoutTax(BigDecimal rate, BigDecimal taxRate) {
        if (!"CNY".equals(currency)) {
            throw new IllegalStateException("仅CNY币种可扣税");
        }
        if (isZero()) {
            return BigDecimal.ZERO;
        }
        BigDecimal divisor = BigDecimal.ONE.add(
            taxRate.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)
        );
        BigDecimal netAmount = amount.divide(divisor, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        return netAmount.divide(rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }
}
```

---

### 5.2 应用示例

#### 完全适合场景

```java
@Entity
@Table(name = "bulk_shipment")
public class BulkShipment extends AbstractDomainRoot {

    // Money 值对象
    @Embedded
    private Money totalAmount = Money.zero();

    // USD 统计金额（保持 BigDecimal）
    @Column(name = "fob_amount_usd", precision = DomainConstants.DECIMAL_PRECISION...)
    private BigDecimal fobAmountUsd = BigDecimal.ZERO;
}

// 使用示例
BulkShipment shipment = new BulkShipment();
shipment.setTotalAmount(Money.of("USD", 15000));

// 汇率转换
BigDecimal usdAmount = shipment.getTotalAmount().toUsd(BigDecimal.valueOf(7.2));
```

#### 需添加 currency 场景

```java
@Entity
@Table(name = "material_purchase_settlement")
public class MaterialPurchaseSettlement extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id")
    private MaterialPurchaseContract contract;

    // 冗余存储币种（创建时从 contract 复制）
    @Column(name = "currency", length = 20)
    private String currency;

    // Money 值对象
    @Embedded
    private Money totalSettledAmount = Money.zero();

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "currency", column = @Column(name = "fee_currency")),
        @AttributeOverride(name = "amount", column = @Column(name = "total_contract_fee_amount"))
    })
    private Money totalContractFeeAmount = Money.zero();

    // 创建时复制币种
    public static MaterialPurchaseSettlement create(MaterialPurchaseContract contract) {
        var settlement = new MaterialPurchaseSettlement();
        settlement.setContract(contract);
        settlement.setSupplier(contract.getSupplier());
        settlement.setCurrency(contract.getCurrency()); // 冗余存储
        return settlement;
    }
}
```

#### 税务分离场景

```java
@Entity
@Table(name = "shipment_cost_ledger")
public class ShipmentCostLedger extends AbstractDomainRoot {

    // Money 值对象（原币金额）
    @Embedded
    private Money money = Money.zero();

    // USD 金额（计算值）
    @Column(name = "amount_usd", precision = DomainConstants.DECIMAL_PRECISION...)
    private BigDecimal amountUsd = BigDecimal.ZERO;

    // 税务金额（保持分离）
    @Column(name = "amount_rmb_net", precision = DomainConstants.DECIMAL_PRECISION...)
    private BigDecimal amountRmbNet;

    @Column(name = "amount_rmb_gross", precision = DomainConstants.DECIMAL_PRECISION...)
    private BigDecimal amountRmbGross;

    // 计算示例
    public void calculateUsd(BigDecimal rate, BigDecimal taxRate) {
        if ("CNY".equals(money.getCurrency())) {
            this.amountUsd = money.toUsdWithoutTax(rate, taxRate);
            this.amountRmbGross = money.getAmount();
            BigDecimal divisor = BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
            this.amountRmbNet = money.getAmount().divide(divisor, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        } else {
            this.amountUsd = money.toUsd(rate);
        }
    }
}
```

---

## 六、JPA 查询注意点

### 6.1 查询穿透规则

```java
// ❌ 错误：JPQL 无法直接访问值对象属性
SELECT s FROM BulkShipment s WHERE s.totalAmount.amount > 1000

// ✅ 正确：穿透到字段名（@Embedded 映射到同一表）
SELECT s FROM BulkShipment s WHERE s.amount > 1000

// ✅ 正确：按币种筛选
SELECT s FROM BulkShipment s WHERE s.currency = 'USD'
```

**说明**：JPA `@Embedded` 会将 Money 的字段映射到实体表的同一列名，查询时直接用字段名。

---

### 6.2 @AttributeOverrides 多 Money 场景

```java
@Entity
public class MaterialPurchaseSettlement {

    @Embedded
    private Money totalSettledAmount = Money.zero(); // currency + amount

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "currency", column = @Column(name = "fee_currency")),
        @AttributeOverride(name = "amount", column = @Column(name = "total_contract_fee_amount"))
    })
    private Money totalContractFeeAmount = Money.zero(); // fee_currency + total_contract_fee_amount
}

// 查询示例
SELECT s FROM MaterialPurchaseSettlement s WHERE s.amount > 1000        // totalSettledAmount.amount
SELECT s FROM MaterialPurchaseSettlement s WHERE s.total_contract_fee_amount > 500  // totalContractFeeAmount.amount
```

---

## 七、实施清单

### 7.1 第一阶段：新模型引入

| 序号 | 任务 | 文件 |
|-----|------|------|
| 1 | 新增 Money 值对象 | domain/shared/Money.java |
| 2 | ShipmentCostLedger 应用 Money | domain/bulk/cost/ShipmentCostLedger.java |
| 3 | ShipmentProfitLedger 应用 Money | domain/bulk/cost/ShipmentProfitLedger.java |

---

### 7.2 第二阶段：已有 currency 实体

| 序号 | 实体 | 改造内容 |
|-----|------|---------|
| 4 | BulkShipment | totalAmount: Money |
| 5 | BulkOrder | totalAmount: Money |
| 6 | DeliveryBooking | totalAmount: Money |
| 7 | DeliveryBookingFee | expectedAmount: Money + actualAmount: Money |
| 8 | DeliveryBookingFeeAllocation | allocatedAmount: Money |
| 9 | PaymentRequest | totalAmount: Money |
| 10 | OtherFee | amount: Money |
| 11 | BulkMaterialCost | consumeAmount: Money（通过 @AttributeOverrides） |
| 12 | BulkMaterialCostFreight | allocatedAmountOriginal: Money |
| 13 | BulkShipmentCostDetail | amount: Money |

---

### 7.3 第三阶段：需添加 currency 实体

| 序号 | 实体 | 改造内容 |
|-----|------|---------|
| 14 | MaterialPurchaseSettlement | 添加 currency + totalSettledAmount: Money + totalContractFeeAmount: Money |
| 15 | ProductionSettlement | 添加 currency + totalSettledAmount: Money + totalContractFeeAmount: Money |
| 16 | MaterialPurchaseSettlementFee | 添加 currency + amount: Money |
| 17 | ProductionSettlementFee | 添加 currency + amount: Money |
| 18 | DeliveryBookingSettlementFee | 添加 currency + expectedAmount: Money + actualAmount: Money |
| 19 | MaterialPurchaseContractFee | 添加 currency + amount: Money |
| 20 | ProductionContractFee | 添加 currency + amount: Money |

---

### 7.4 数据库迁移

```sql
-- 第三阶段：添加 currency 字段
ALTER TABLE material_purchase_settlement ADD COLUMN currency VARCHAR(20);
ALTER TABLE production_settlement ADD COLUMN currency VARCHAR(20);
ALTER TABLE material_purchase_settlement_fee ADD COLUMN currency VARCHAR(20);
ALTER TABLE production_settlement_fee ADD COLUMN currency VARCHAR(20);
ALTER TABLE delivery_booking_settlement_fee ADD COLUMN currency VARCHAR(20);
ALTER TABLE material_purchase_contract_fee ADD COLUMN currency VARCHAR(20);
ALTER TABLE production_contract_fee ADD COLUMN currency VARCHAR(20);

-- 数据迁移：从父数据复制 currency
UPDATE material_purchase_settlement s 
SET currency = (SELECT c.currency FROM material_purchase_contract c WHERE c.id = s.contract_id);

UPDATE production_settlement s 
SET currency = (SELECT c.payment_currency FROM production_contract c WHERE c.id = s.contract_id);
```

---

## 八、注意事项

### 8.1 开发规范

| 注意点 | 说明 |
|-----|------|
| **JPQL 查询** | 用字段名 `amount`，不用 `money.amount` |
| **静态工厂** | 用 `Money.of(currency, amount)` 创建，不用 `new Money()` |
| **值对象特性** | 不直接修改 Money，用 `withAmount()` 创建新对象 |
| **税务分离** | Money 封装原币，税务字段保持分离 |
| **冗余币种** | 子数据创建时从父数据复制 currency |

---

### 8.2 文档位置

| 文档 | 位置 |
|-----|------|
| Money 值对象方案 | dev/buffer/Money值对象方案.md |
| 收支模型方案 | dev/buffer/收支模型分析.md |

---

## 九、总结

| 维度 | 说明 |
|-----|------|
| **系统现状** | 110+ amount 字段，36 currency 字段，设计不一致 |
| **核心问题** | 币种继承导致实体不独立，查询依赖 JOIN |
| **改造方案** | 冗余币种设计 + Money 值对象封装 |
| **适用范围** | 31 个场景（14 完全适合 + 13 需添加 currency + 4 部分适合） |
| **收益** | 实体独立、查询简化、语义清晰、历史追溯 |
| **代价** | currency 字段冗余（一个 VARCHAR(20)），创建时复制 |

---

方案更新完毕。