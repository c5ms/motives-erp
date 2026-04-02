package com.motiveschina.erp.application.service.infrastructure;

import com.motiveschina.erp.domain.sys.exchange.ExchangeRateList;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRateProvider;
import com.motiveschina.erp.domain.sys.exchange.MonthlyExchangeRate;
import com.motiveschina.erp.domain.sys.exchange.MonthlyExchangeRateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DefaultExchangeRateProvider implements ExchangeRateProvider {

    private final MonthlyExchangeRateRepository monthlyExchangeRateRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<BigDecimal> find(YearMonth month, String currency) {
        if (currency == null || currency.isEmpty()) {
            return Optional.empty();
        }
        List<MonthlyExchangeRate> rows = monthlyExchangeRateRepository.findByYearAndMonthOrderByCurrencyAsc(
            month.getYear(), month.getMonthValue());
        for (MonthlyExchangeRate r : rows) {
            if (currency.equals(r.getCurrency())) {
                return Optional.of(r.getRate());
            }
        }
        return Optional.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public ExchangeRateList findAll(YearMonth month, Set<String> currencies) {
        if (currencies == null || currencies.isEmpty()) {
            return ExchangeRateList.empty();
        }
        List<MonthlyExchangeRate> rows = monthlyExchangeRateRepository.findByYearAndMonthOrderByCurrencyAsc(
            month.getYear(), month.getMonthValue());
        Map<String, BigDecimal> map = new HashMap<>();
        for (MonthlyExchangeRate r : rows) {
            if (currencies.contains(r.getCurrency())) {
                map.put(r.getCurrency(), r.getRate());
            }
        }
        return ExchangeRateList.of(map);
    }
}
