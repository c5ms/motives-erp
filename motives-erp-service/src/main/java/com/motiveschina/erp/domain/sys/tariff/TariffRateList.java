package com.motiveschina.erp.domain.sys.tariff;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 税率列表值对象。
 * <p>
 * 封装多个关税税率实体，提供总税率计算和税金计算方法。
 * </p>
 */
public class TariffRateList {

    private final List<TariffRate> rates;

    private TariffRateList(List<TariffRate> rates) {
        this.rates = rates != null ? rates : Collections.emptyList();
    }

    public static TariffRateList empty() {
        return new TariffRateList(Collections.emptyList());
    }

    public static TariffRateList of(List<TariffRate> rates) {
        return new TariffRateList(rates);
    }

    /**
     * 获取总税率
     * 公式：总税率 = Σ(rate)
     */
    public BigDecimal getTotalRate() {
        return rates.stream()
            .map(TariffRate::getRate)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 计算税金
     * 公式：税金 = 金额 × 总税率
     */
    public BigDecimal calculateTaxAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return amount.multiply(getTotalRate());
    }
}
