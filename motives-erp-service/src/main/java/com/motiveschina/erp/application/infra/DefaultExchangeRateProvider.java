package com.motiveschina.erp.application.infra;

import com.motiveschina.erp.domain.sys.exchange.ExchangeRateList;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRateProvider;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRate;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DefaultExchangeRateProvider implements ExchangeRateProvider {

    private final ExchangeRateRepository exchangeRateRepository;

    @Override
    @Transactional(readOnly = true)
    public ExchangeRateList get(LocalDate date, Set<String> currencies) {
        if (currencies == null || currencies.isEmpty()) {
            return ExchangeRateList.empty();
        }
        List<ExchangeRate> rows = exchangeRateRepository.findByYearAndMonthOrderByCurrencyAsc(date.getYear(), date.getMonthValue());
        Map<String, BigDecimal> map = new HashMap<>();
        for (ExchangeRate r : rows) {
            if (currencies.contains(r.getCurrency())) {
                map.put(r.getCurrency(), r.getRate());
            }
        }
        return ExchangeRateList.of(map);
    }
}
