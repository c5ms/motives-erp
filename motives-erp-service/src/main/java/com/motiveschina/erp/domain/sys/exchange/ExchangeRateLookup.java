package com.motiveschina.erp.domain.sys.exchange;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Map;
import java.util.Set;

/**
 * 读全局月度汇率（含按月起回退），供业务单据解析对美元汇率。
 * 实现在应用层；业务 Service 仅依赖本接口，不依赖 ExchangeRateService。
 */
public interface ExchangeRateLookup {

    Map<String, BigDecimal> resolveRates(YearMonth startMonth, Set<String> requiredCurrencies);

    BigDecimal resolveRateForCurrency(YearMonth startMonth, String currency);
}
