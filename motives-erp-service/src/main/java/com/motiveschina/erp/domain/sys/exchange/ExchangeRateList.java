package com.motiveschina.erp.domain.sys.exchange;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class ExchangeRateList {

    private final Map<String, BigDecimal> rates;

    private ExchangeRateList(Map<String, BigDecimal> rates) {
        this.rates = rates != null ? rates : Collections.emptyMap();
    }

    public Optional<BigDecimal> get(String currency) {
        if (currency == null || currency.isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(rates.get(currency));
    }

    public Set<String> currencies() {
        return rates.keySet();
    }

    public boolean isEmpty() {
        return rates.isEmpty();
    }

    public static ExchangeRateList empty() {
        return new ExchangeRateList(Collections.emptyMap());
    }

    public static ExchangeRateList of(Map<String, BigDecimal> rates) {
        return new ExchangeRateList(rates);
    }
}