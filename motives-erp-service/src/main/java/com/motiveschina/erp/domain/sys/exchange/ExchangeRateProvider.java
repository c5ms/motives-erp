package com.motiveschina.erp.domain.sys.exchange;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Optional;
import java.util.Set;

public interface ExchangeRateProvider {

    Optional<BigDecimal> find(YearMonth month, String currency);

    ExchangeRateList findAll(YearMonth month, Set<String> currencies);
}
