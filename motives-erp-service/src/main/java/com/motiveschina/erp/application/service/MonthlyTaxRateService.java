package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.TaxRateMaintainCommand;
import com.motiveschina.erp.application.model.dto.MonthlyTaxRateCountryDto;
import com.motiveschina.erp.application.model.dto.MonthlyTaxRateSummaryDto;
import com.motiveschina.erp.application.model.dto.TaxRateDto;
import com.motiveschina.erp.domain.sys.tax.MonthlyTaxRate;
import com.motiveschina.erp.domain.sys.tax.MonthlyTaxRateRepository;
import com.motiveschina.erp.domain.sys.tax.TaxCategory;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 税率配置维护服务。
 * <p>
 * 提供税率的维护、查询功能，支持时间段管理。
 * </p>
 */
@Service
@RequiredArgsConstructor
public class MonthlyTaxRateService {

    private final MonthlyTaxRateRepository monthlyTaxRateRepository;

    /**
     * 维护税率配置
     * 规则：同一国家+税种的时间段不可重叠
     */
    @Transactional(rollbackFor = Exception.class)
    public MonthlyTaxRateCountryDto maintain(TaxRateMaintainCommand command) {
        AssertionUtils.must(command.getCountry() != null && !command.getCountry().isEmpty(), "国家不能为空");
        AssertionUtils.must(command.getEffectiveDate() != null, "生效日期不能为空");
        AssertionUtils.must(command.getExpiryDate() != null, "失效日期不能为空");
        AssertionUtils.must(command.getExpiryDate().compareTo(command.getEffectiveDate()) >= 0, "失效日期必须大于等于生效日期");
        AssertionUtils.must(command.getRates() != null && !command.getRates().isEmpty(), "税率列表不能为空");

        // 规则：检查基础税率只有一个
        long baseCount = command.getRates().stream()
            .filter(r -> "BASE".equals(r.getTaxCategory()))
            .count();
        AssertionUtils.must(baseCount <= 1, "基础税率只能有一个");

        // 规则：检查时间段是否重叠（排除自身ID）
        for (TaxRateMaintainCommand.TaxRateItem item : command.getRates()) {
            List<MonthlyTaxRate> overlapping = monthlyTaxRateRepository.findOverlappingByCountryAndTaxTypeAndDateRange(
                command.getCountry(), item.getTaxType(), item.getId(),
                command.getEffectiveDate(), command.getExpiryDate()
            );
            AssertionUtils.must(overlapping.isEmpty(), "税种[" + item.getTaxType() + "]在指定时间段内已存在配置，时间段不可重叠");
        }

        // 先删除同一时间段同国家的原有配置
        Specification<MonthlyTaxRate> deleteSpec = Specifications.query(MonthlyTaxRate.class)
            .and((root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.country), command.getCountry()))
            .and((root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.effectiveDate), command.getEffectiveDate()))
            .and((root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.expiryDate), command.getExpiryDate()))
            .getSpec();
        List<MonthlyTaxRate> existingRates = monthlyTaxRateRepository.findAll(deleteSpec);
        monthlyTaxRateRepository.deleteAll(existingRates);

        // 保存新的税率配置
        for (TaxRateMaintainCommand.TaxRateItem item : command.getRates()) {
            MonthlyTaxRate rate = new MonthlyTaxRate();
            rate.setCountry(command.getCountry());
            rate.setTaxCategory(TaxCategory.valueOf(item.getTaxCategory()));
            rate.setTaxType(item.getTaxType());
            rate.setRate(item.getRate());
            rate.setEffectiveDate(command.getEffectiveDate());
            rate.setExpiryDate(command.getExpiryDate());
            rate.setRemark(command.getRemark());
            rate.validate();
            monthlyTaxRateRepository.save(rate);
        }

        return getByCountryAndDateRange(command.getCountry(), command.getEffectiveDate(), command.getExpiryDate());
    }

    /**
     * 查询指定国家和时间段内的税率明细
     */
    @Transactional(readOnly = true)
    public MonthlyTaxRateCountryDto getByCountryAndDateRange(String country, LocalDate effectiveDate, LocalDate expiryDate) {
        Specification<MonthlyTaxRate> spec = Specifications.query(MonthlyTaxRate.class)
            .and((root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.country), country))
            .and((root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.effectiveDate), effectiveDate))
            .and((root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.expiryDate), expiryDate))
            .getSpec();

        List<MonthlyTaxRate> rows = monthlyTaxRateRepository.findAll(spec);

        MonthlyTaxRateCountryDto dto = new MonthlyTaxRateCountryDto();
        dto.setCountry(country);
        dto.setEffectiveDate(effectiveDate);
        dto.setExpiryDate(expiryDate);

        for (MonthlyTaxRate r : rows) {
            TaxRateDto line = new TaxRateDto();
            line.setId(r.getId());
            line.setTaxCategory(r.getTaxCategory().name());
            line.setTaxType(r.getTaxType());
            line.setRate(r.getRate());
            dto.getRates().add(line);

            if (r.getRemark() != null) {
                dto.setRemark(r.getRemark());
            }
        }

        return dto;
    }

    /**
     * 查询税率配置汇总列表
     */
    @Transactional(readOnly = true)
    public Page<MonthlyTaxRateSummaryDto> listSummaries(String country, LocalDate effectiveDateFrom, LocalDate effectiveDateTo, Pageable pageable) {
        Specification<MonthlyTaxRate> spec = Specifications.query(MonthlyTaxRate.class)
            .and(country != null && !country.isEmpty(), (root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.country), country))
            .and(effectiveDateFrom != null, (root, q, b) -> b.greaterThanOrEqualTo(root.get(MonthlyTaxRate.Fields.effectiveDate), effectiveDateFrom))
            .and(effectiveDateTo != null, (root, q, b) -> b.lessThanOrEqualTo(root.get(MonthlyTaxRate.Fields.effectiveDate), effectiveDateTo))
            .getSpec();

        List<MonthlyTaxRate> all = monthlyTaxRateRepository.findAll(spec,
            Sort.by(Sort.Order.desc(MonthlyTaxRate.Fields.effectiveDate), Sort.Order.asc(MonthlyTaxRate.Fields.country)));

        // 按 国家-生效日期-失效日期 分组
        Map<String, List<MonthlyTaxRate>> grouped = all.stream()
            .collect(Collectors.groupingBy(m -> m.getCountry() + "-" + m.getEffectiveDate() + "-" + m.getExpiryDate()));

        List<MonthlyTaxRateSummaryDto> summaries = new ArrayList<>();
        for (List<MonthlyTaxRate> rows : grouped.values()) {
            MonthlyTaxRate first = rows.get(0);
            Optional<String> remark = rows.stream()
                .map(MonthlyTaxRate::getRemark)
                .filter(Objects::nonNull)
                .findFirst();

            // 计算总税率
            BigDecimal totalRate = rows.stream()
                .map(MonthlyTaxRate::getRate)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            summaries.add(new MonthlyTaxRateSummaryDto(
                first.getCountry(),
                first.getEffectiveDate(),
                first.getExpiryDate(),
                rows.size(),
                totalRate,
                remark.orElse(null)
            ));
        }

        summaries.sort(
            Comparator.comparing(MonthlyTaxRateSummaryDto::getEffectiveDate, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(MonthlyTaxRateSummaryDto::getCountry, Comparator.nullsLast(String::compareTo))
        );

        int start = (int) pageable.getOffset();
        int total = summaries.size();
        if (start >= total) {
            return new PageImpl<>(List.of(), pageable, total);
        }
        int end = Math.min(start + pageable.getPageSize(), total);
        return new PageImpl<>(summaries.subList(start, end), pageable, total);
    }

    /**
     * 删除税率配置
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        MonthlyTaxRate rate = monthlyTaxRateRepository.require(id);
        monthlyTaxRateRepository.delete(rate);
    }

    /**
     * 删除指定国家和时间段的所有税率配置
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteByCountryAndDateRange(String country, LocalDate effectiveDate, LocalDate expiryDate) {
        Specification<MonthlyTaxRate> spec = Specifications.query(MonthlyTaxRate.class)
            .and((root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.country), country))
            .and((root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.effectiveDate), effectiveDate))
            .and((root, q, b) -> b.equal(root.get(MonthlyTaxRate.Fields.expiryDate), expiryDate))
            .getSpec();
        List<MonthlyTaxRate> rates = monthlyTaxRateRepository.findAll(spec);
        monthlyTaxRateRepository.deleteAll(rates);
    }

    /**
     * 查询指定国家和日期生效的税率明细
     */
    @Transactional(readOnly = true)
    public List<TaxRateDto> findByCountryAndDate(String country, LocalDate date) {
        List<MonthlyTaxRate> rows = monthlyTaxRateRepository.findByCountryAndEffectiveDate(country, date);
        return rows.stream().map(r -> {
            TaxRateDto dto = new TaxRateDto();
            dto.setId(r.getId());
            dto.setCountry(r.getCountry());
            dto.setTaxCategory(r.getTaxCategory().name());
            dto.setTaxType(r.getTaxType());
            dto.setRate(r.getRate());
            dto.setEffectiveDate(r.getEffectiveDate());
            dto.setExpiryDate(r.getExpiryDate());
            dto.setRemark(r.getRemark());
            return dto;
        }).toList();
    }
}
