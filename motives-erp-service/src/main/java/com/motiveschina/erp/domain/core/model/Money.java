package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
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

    public static final String CNY = "CNY";
    public static final String USD = "USD";

    @Column(name = "currency", length = 20)
    private String currency;

    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount = BigDecimal.ZERO;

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

    public static boolean isRmb(String currency) {
        return CNY.equals(currency);
    }

    public static boolean isUsd(String currency) {
        return USD.equals(currency);
    }

    public boolean isZero() {
        return amount == null || amount.compareTo(BigDecimal.ZERO) == 0;
    }

    public boolean isPositive() {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isNegative() {
        return amount != null && amount.compareTo(BigDecimal.ZERO) < 0;
    }

    public Money withAmount(BigDecimal newAmount) {
        return Money.of(this.currency, newAmount);
    }

    public Money withCurrency(String newCurrency) {
        return Money.of(newCurrency, this.amount);
    }

    /**
     * 转换为 USD（返回 Money 对象）
     * <p>
     * 规则：返回新的 Money 对象，币种转换为 USD
     * </p>
     */
    public Money toUsd(BigDecimal rate) {
        if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("汇率无效");
        }
        if (isZero()) {
            return Money.of(USD, BigDecimal.ZERO);
        }
        var usdAmount = amount.divide(rate, DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
        return Money.of(USD, usdAmount);
    }

    /**
     * 计算税额（返回 Money 对象）
     * <p>
     * 公式：税额 = 含税金额 × 税率 / (1 + 税率)
     * <br>
     * 规则：税率为空或零时返回零
     * <br>
     * 规则：返回新的 Money 对象，币种保持不变
     * </p>
     */
    public Money calculateTax(BigDecimal taxRate) {
        if (taxRate == null || taxRate.compareTo(BigDecimal.ZERO) <= 0) {
            return Money.of(this.currency, BigDecimal.ZERO);
        }
        var effectiveRate = taxRate.divide(BigDecimal.valueOf(100), DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
        var divisor = BigDecimal.ONE.add(effectiveRate);
        var taxAmount = amount.multiply(effectiveRate).divide(divisor, DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
        return Money.of(this.currency, taxAmount);
    }

    /**
     * 计算不含税金额（返回 Money 对象）
     * <p>
     * 公式：不含税金额 = 含税金额 - 税额
     * <br>
     * 规则：返回新的 Money 对象，币种保持不变
     * </p>
     */
    public Money calculateAmountWithoutTax(BigDecimal taxRate) {
        return this.subtract(calculateTax(taxRate));
    }

    /**
     * 减去金额（返回新 Money 对象）
     * <p>
     * 规则：不改变当前 Money，返回新的 Money 对象（值对象不可变）
     * <br>
     * 规则：币种保持不变
     * </p>
     */
    public Money subtract(BigDecimal subtrahend) {
        if (subtrahend == null) {
            return this;
        }
        return Money.of(this.currency, this.amount.subtract(subtrahend));
    }

    /**
     * 减去金额（返回新 Money 对象）
     * <p>
     * 规则：不改变当前 Money，返回新的 Money 对象（值对象不可变）
     * <br>
     * 规则：币种必须相同才能相减
     * </p>
     */
    public Money subtract(Money subtrahend) {
        if (subtrahend == null || subtrahend.isZero()) {
            return this;
        }
        if (!this.currency.equals(subtrahend.currency)) {
            throw new IllegalArgumentException("币种不同，无法相减: " + this.currency + " vs " + subtrahend.currency);
        }
        return Money.of(this.currency, this.amount.subtract(subtrahend.amount));
    }
}
