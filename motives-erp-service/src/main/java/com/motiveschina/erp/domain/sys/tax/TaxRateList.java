package com.motiveschina.erp.domain.sys.tax;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * 税率列表值对象。
 * <p>
 * 封装多个税率，提供总税率计算和税金计算方法。
 * </p>
 */
public class TaxRateList {

    private final List<TaxRate> rates;

    private TaxRateList(List<TaxRate> rates) {
        this.rates = rates != null ? rates : Collections.emptyList();
    }

    /**
     * 获取总税率
     * 公式：总税率 = Σ(rate)
     */
    public BigDecimal getTotalRate() {
        return rates.stream()
            .map(TaxRate::getRate)
            .filter(r -> r != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取基础税率
     */
    public Optional<TaxRate> getBaseRate() {
        return rates.stream()
            .filter(r -> r.getTaxCategory() == TaxCategory.BASE)
            .findFirst();
    }

    /**
     * 获取附加税率列表
     */
    public List<TaxRate> getAdditionalRates() {
        return rates.stream()
            .filter(r -> r.getTaxCategory() == TaxCategory.ADDITIONAL)
            .toList();
    }

    /**
     * 计算税金
     * 公式：税金 = 清关单价 × 总税率 × 出运数量
     */
    public BigDecimal calculateTaxAmount(BigDecimal clearanceUnitPrice, BigDecimal quantity) {
        if (clearanceUnitPrice == null || clearanceUnitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return clearanceUnitPrice.multiply(getTotalRate()).multiply(quantity);
    }

    public static TaxRateList empty() {
        return new TaxRateList(Collections.emptyList());
    }

    public static TaxRateList of(List<TaxRate> rates) {
        return new TaxRateList(rates);
    }
}