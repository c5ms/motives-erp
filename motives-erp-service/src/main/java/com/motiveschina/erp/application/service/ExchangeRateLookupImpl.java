package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.common.SystemConstants;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRateLookup;
import com.motiveschina.erp.domain.sys.exchange.MonthlyExchangeRate;
import com.motiveschina.erp.domain.sys.exchange.MonthlyExchangeRateRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class ExchangeRateLookupImpl implements ExchangeRateLookup {

    private static final int MAX_MONTH_FALLBACK = 1200;

    private final MonthlyExchangeRateRepository monthlyExchangeRateRepository;

    @Override
    @Transactional(readOnly = true)
    public Map<String, BigDecimal> resolveRates(YearMonth startMonth, Set<String> requiredCurrencies) {
        return doResolveRates(startMonth, requiredCurrencies);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal resolveRateForCurrency(YearMonth startMonth, String currency) {
        if (currency == null || SystemConstants.CURRENCY_USD.equals(currency)) {
            return BigDecimal.ONE;
        }
        return doResolveRates(startMonth, Set.of(currency)).get(currency);
    }

    private Map<String, BigDecimal> doResolveRates(YearMonth startMonth, Set<String> requiredCurrencies) {
        if (requiredCurrencies == null || requiredCurrencies.isEmpty()) {
            return Map.of();
        }
        Set<String> fromDb = new HashSet<>();
        for (String c : requiredCurrencies) {
            if (c != null && !c.isEmpty() && !SystemConstants.CURRENCY_USD.equals(c)) {
                fromDb.add(c);
            }
        }
        if (fromDb.isEmpty()) {
            Map<String, BigDecimal> onlyUsd = new HashMap<>();
            for (String c : requiredCurrencies) {
                if (c != null && !c.isEmpty()) {
                    onlyUsd.put(c, BigDecimal.ONE);
                }
            }
            return onlyUsd;
        }

        YearMonth ym = startMonth;
        for (int i = 0; i < MAX_MONTH_FALLBACK; i++) {
            List<MonthlyExchangeRate> rows = monthlyExchangeRateRepository.findByYearAndMonthOrderByCurrencyAsc(
                ym.getYear(), ym.getMonthValue());
            if (!rows.isEmpty()) {
                Map<String, BigDecimal> map = new HashMap<>();
                for (MonthlyExchangeRate r : rows) {
                    map.put(r.getCurrency(), r.getRate());
                }
                map.putIfAbsent(SystemConstants.CURRENCY_USD, BigDecimal.ONE);
                for (String c : fromDb) {
                    BigDecimal rate = map.get(c);
                    AssertionUtils.must(
                        rate != null && rate.compareTo(BigDecimal.ZERO) > 0,
                        "请先维护币种 " + c + " 的汇率"
                    );
                }
                Map<String, BigDecimal> out = new HashMap<>();
                for (String c : requiredCurrencies) {
                    if (c == null || c.isEmpty()) {
                        continue;
                    }
                    if (SystemConstants.CURRENCY_USD.equals(c)) {
                        out.put(c, BigDecimal.ONE);
                    } else {
                        out.put(c, map.get(c));
                    }
                }
                return out;
            }
            ym = ym.minusMonths(1);
        }
        throw BusinessException.of("请先维护汇率");
    }
}
