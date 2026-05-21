package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.TariffRateConverter;
import com.motiveschina.erp.application.model.dto.TariffRateDto;
import com.motiveschina.erp.application.model.query.TariffRateQuery;
import com.motiveschina.erp.domain.sys.tax.TariffRate;
import com.motiveschina.erp.domain.sys.tax.TariffRateRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TariffRateService {

    private final TariffRateRepository tariffRateRepository;
    private final TariffRateConverter tariffRateConverter;

    @Transactional(readOnly = true)
    public Page<TariffRateDto> query(TariffRateQuery query, Pageable pageable) {
        return tariffRateRepository.findAll(buildSpec(query), pageable).map(tariffRateConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<TariffRateDto> getById(Long id) {
        return tariffRateRepository.findById(id).map(tariffRateConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public TariffRateDto save(TariffRateDto dto) {
        TariffRate tariffRate = Optional.ofNullable(dto.getId())
            .map(tariffRateRepository::require)
            .orElseGet(TariffRate::new);

        tariffRate.setCountry(dto.getCountry());
        tariffRate.setEffectiveDate(dto.getEffectiveDate());
        tariffRate.setExpiryDate(dto.getExpiryDate());
        tariffRate.setTaxType(dto.getTaxType());
        tariffRate.setRate(dto.getRate());
        tariffRate.setRemark(dto.getRemark());
        tariffRate.validate();

        validateNoOverlap(tariffRate);

        tariffRateRepository.save(tariffRate);
        return tariffRateConverter.toDto(tariffRate);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        TariffRate tariffRate = tariffRateRepository.require(id);
        tariffRateRepository.delete(tariffRate);
    }

    private void validateNoOverlap(TariffRate tariffRate) {
        List<TariffRate> overlapping = tariffRateRepository.findOverlappingByCountryAndTaxTypeAndDateRange(
            tariffRate.getCountry(),
            tariffRate.getTaxType(),
            tariffRate.getId(),
            tariffRate.getEffectiveDate(),
            tariffRate.getExpiryDate()
        );
        AssertionUtils.must(overlapping.isEmpty(), "同一时间段同一税种不能重复");
    }

    private org.springframework.data.jpa.domain.Specification<TariffRate> buildSpec(TariffRateQuery query) {
        return Specifications.query(TariffRate.class)
            .and(StringUtils.isNotBlank(query.getCountry()), (root, q, b) -> b.equal(root.get("country"), query.getCountry()))
            .and(StringUtils.isNotBlank(query.getTaxType()), (root, q, b) -> b.like(root.get("taxType"), "%" + query.getTaxType() + "%"))
            .and(Objects.nonNull(query.getEffectiveDateFrom()), (root, q, b) -> b.greaterThanOrEqualTo(root.get("effectiveDate"), query.getEffectiveDateFrom()))
            .and(Objects.nonNull(query.getEffectiveDateTo()), (root, q, b) -> b.lessThanOrEqualTo(root.get("effectiveDate"), query.getEffectiveDateTo()))
            .getSpec();
    }
}