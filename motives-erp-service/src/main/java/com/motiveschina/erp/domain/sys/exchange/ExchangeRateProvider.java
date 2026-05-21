package com.motiveschina.erp.domain.sys.exchange;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Set;

public interface ExchangeRateProvider {

    ExchangeRateList get(LocalDate date, Set<String> currencies);
}
