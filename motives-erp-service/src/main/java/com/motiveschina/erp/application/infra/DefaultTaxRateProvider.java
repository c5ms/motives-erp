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
        Optional<MonthlyTaxRate> opt = monthlyTaxRateRepository.findByCountryAndEffectiveDate(country, date);
        if (opt.isEmpty()) {
            return Collections.emptyList();
        }
        MonthlyTaxRate entity = opt.get();
        return entity.getRates().stream()
            .map(item -> TaxRate.of(item.getTaxType(), item.getRate()))
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BigDecimal> findTotalRate(LocalDate date, String country) {
        if (country == null || country.isEmpty()) {
            return Optional.empty();
        }
        Optional<MonthlyTaxRate> opt = monthlyTaxRateRepository.findByCountryAndEffectiveDate(country, date);
        if (opt.isEmpty()) {
            return Optional.empty();
        }
        BigDecimal totalRate = opt.get().getTotalRate();
        if (totalRate.compareTo(BigDecimal.ZERO) == 0) {
            return Optional.empty();
        }
        return Optional.of(totalRate);
    }
}