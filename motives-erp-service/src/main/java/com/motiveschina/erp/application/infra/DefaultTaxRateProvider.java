package com.motiveschina.erp.application.infra;

import com.motiveschina.erp.domain.sys.tax.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * 默认税率提供者实现。
 * <p>
 * 从数据库查询税率数据，转换为 TaxRate 值对象。
 * 支持按日期范围查询生效的税率配置。
 * </p>
 */
@Component
@RequiredArgsConstructor
public class DefaultTaxRateProvider implements TaxRateProvider {

    private final MonthlyTaxRateRepository monthlyTaxRateRepository;

    @Override
    @Transactional(readOnly = true)
    public List<TaxRate> findAll(LocalDate date, String country) {
        if (country == null || country.isEmpty()) {
            return Collections.emptyList();
        }
        List<MonthlyTaxRate> rows = monthlyTaxRateRepository.findByCountryAndEffectiveDate(country, date);
        return rows.stream()
            .map(r -> TaxRate.of(r.getTaxCategory(), r.getTaxType(), r.getRate()))
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BigDecimal> findTotalRate(LocalDate date, String country) {
        TaxRateList list = TaxRateList.of(findAll(date, country));
        if (list.getTotalRate().compareTo(BigDecimal.ZERO) == 0) {
            return Optional.empty();
        }
        return Optional.of(list.getTotalRate());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TaxRate> findBaseRate(LocalDate date, String country) {
        List<MonthlyTaxRate> rows = monthlyTaxRateRepository.findByCountryAndEffectiveDateAndTaxCategory(country, date, TaxCategory.BASE);
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(TaxRate.of(rows.get(0).getTaxCategory(), rows.get(0).getTaxType(), rows.get(0).getRate()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxRate> findAdditionalRates(LocalDate date, String country) {
        List<MonthlyTaxRate> rows = monthlyTaxRateRepository.findByCountryAndEffectiveDateAndTaxCategory(country, date, TaxCategory.ADDITIONAL);
        return rows.stream()
            .map(r -> TaxRate.of(r.getTaxCategory(), r.getTaxType(), r.getRate()))
            .toList();
    }
}