package com.motiveschina.erp.application.infra;

import com.motiveschina.erp.domain.sys.tariff.TariffRateList;
import com.motiveschina.erp.domain.sys.tariff.TariffRateRepository;
import com.motiveschina.erp.domain.sys.tariff.TariffRateProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * 默认关税税率提供者实现。
 * <p>
 * 从数据库查询关税税率数据。
 * 支持按日期范围查询生效的关税税率配置。
 * </p>
 */
@Component
@RequiredArgsConstructor
public class DefaultTariffRateProvider implements TariffRateProvider {

    private final TariffRateRepository tariffRateRepository;

    @Override
    @Transactional(readOnly = true)
    public TariffRateList get(LocalDate date, String country) {
        if (country == null || country.isEmpty()) {
            return TariffRateList.empty();
        }
        var list = tariffRateRepository.findByCountryAndEffectiveDate(country, date);
        return TariffRateList.of(list);
    }

}
