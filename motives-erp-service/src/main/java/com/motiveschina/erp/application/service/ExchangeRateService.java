package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.ExchangeRateMaintainCommand;
import com.motiveschina.erp.application.model.dto.CurrencyExchangeRateDto;
import com.motiveschina.erp.application.model.dto.MonthlyExchangeRateMonthDto;
import com.motiveschina.erp.application.model.dto.MonthlyExchangeRateSummaryDto;
import com.motiveschina.erp.application.common.SystemConstants;
import com.motiveschina.erp.domain.sys.dictionary.BizDict;
import com.motiveschina.erp.domain.sys.dictionary.BizDictRepository;
import com.motiveschina.erp.domain.sys.dictionary.BizDictStatus;
import com.motiveschina.erp.domain.sys.exchange.MonthlyExchangeRate;
import com.motiveschina.erp.domain.sys.exchange.MonthlyExchangeRateRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.security.Principal;
import com.motiveschina.erp.framework.security.SecurityUtils;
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
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExchangeRateService {

    private static final int MAX_MONTH_FALLBACK = 1200;

    private final MonthlyExchangeRateRepository monthlyExchangeRateRepository;
    private final BizDictRepository bizDictRepository;

    @Transactional(rollbackFor = Exception.class)
    public MonthlyExchangeRateMonthDto maintain(ExchangeRateMaintainCommand command) {
        List<BizDict> enabledCurrencies = listEnabledCurrencyDicts();
        AssertionUtils.must(!enabledCurrencies.isEmpty(), "业务字典中未配置币种");

        Map<String, BigDecimal> input = new HashMap<>();
        if (command.getRates() != null) {
            for (ExchangeRateMaintainCommand.CurrencyRateItem item : command.getRates()) {
                if (item.getCurrency() != null && item.getRate() != null) {
                    input.put(item.getCurrency(), item.getRate());
                }
            }
        }

        LocalDateTime now = LocalDateTime.now();
        String user = SecurityUtils.getPrincipal().map(Principal::getName).orElse("system");

        for (BizDict d : enabledCurrencies) {
            String code = d.getCode();
            BigDecimal rate = SystemConstants.CURRENCY_USD.equals(code) ? BigDecimal.ONE : input.get(code);
            AssertionUtils.must(
                rate != null && rate.compareTo(BigDecimal.ZERO) > 0,
                "请填写币种 " + code + " 的汇率"
            );
        }

        List<MonthlyExchangeRate> existing = monthlyExchangeRateRepository.findByYearAndMonthOrderByCurrencyAsc(
            command.getYear(), command.getMonth());
        Map<String, MonthlyExchangeRate> byCurrency = existing.stream()
            .collect(Collectors.toMap(MonthlyExchangeRate::getCurrency, e -> e, (a, b) -> a));

        for (BizDict d : enabledCurrencies) {
            String code = d.getCode();
            BigDecimal rate = SystemConstants.CURRENCY_USD.equals(code) ? BigDecimal.ONE : input.get(code);
            MonthlyExchangeRate row = byCurrency.get(code);
            if (row == null) {
                row = new MonthlyExchangeRate();
                row.setYear(command.getYear());
                row.setMonth(command.getMonth());
                row.setCurrency(code);
            }
            row.setRate(rate);
            row.setMaintainedBy(user);
            row.setMaintainedAt(now);
            monthlyExchangeRateRepository.save(row);
        }

        return getByYearMonth(command.getYear(), command.getMonth());
    }

    @Transactional(rollbackFor = Exception.class)
    public MonthlyExchangeRateMonthDto copyFromLastMonth(int year, int month) {
        YearMonth target = YearMonth.of(year, month);
        YearMonth cursor = target.minusMonths(1);
        LocalDateTime now = LocalDateTime.now();
        String user = SecurityUtils.getPrincipal().map(Principal::getName).orElse("system");

        for (int i = 0; i < MAX_MONTH_FALLBACK; i++) {
            if (monthlyExchangeRateRepository.existsByYearAndMonth(cursor.getYear(), cursor.getMonthValue())) {
                List<MonthlyExchangeRate> src = monthlyExchangeRateRepository.findByYearAndMonthOrderByCurrencyAsc(
                    cursor.getYear(), cursor.getMonthValue());
                monthlyExchangeRateRepository.deleteByYearAndMonth(year, month);
                for (MonthlyExchangeRate s : src) {
                    MonthlyExchangeRate n = new MonthlyExchangeRate();
                    n.setYear(year);
                    n.setMonth(month);
                    n.setCurrency(s.getCurrency());
                    n.setRate(s.getRate());
                    n.setMaintainedBy(user);
                    n.setMaintainedAt(now);
                    monthlyExchangeRateRepository.save(n);
                }
                return getByYearMonth(year, month);
            }
            cursor = cursor.minusMonths(1);
        }
        throw BusinessException.of("没有可复制的历史汇率");
    }

    @Transactional(readOnly = true)
    public MonthlyExchangeRateMonthDto getByYearMonth(int year, int month) {
        List<MonthlyExchangeRate> rows = monthlyExchangeRateRepository.findByYearAndMonthOrderByCurrencyAsc(year, month);
        MonthlyExchangeRateMonthDto dto = new MonthlyExchangeRateMonthDto();
        dto.setYear(year);
        dto.setMonth(month);
        for (MonthlyExchangeRate r : rows) {
            CurrencyExchangeRateDto line = new CurrencyExchangeRateDto();
            line.setId(r.getId());
            line.setCurrency(r.getCurrency());
            line.setRate(r.getRate());
            dto.getRates().add(line);
        }
        return dto;
    }

    @Transactional(readOnly = true)
    public Page<MonthlyExchangeRateSummaryDto> listMonthSummaries(Integer year, Integer month, Pageable pageable) {
        Specification<MonthlyExchangeRate> spec = Specifications.query(MonthlyExchangeRate.class)
            .and(year != null, (root, q, b) -> b.equal(root.get("year"), year))
            .and(month != null, (root, q, b) -> b.equal(root.get("month"), month))
            .getSpec();
        List<MonthlyExchangeRate> all = monthlyExchangeRateRepository.findAll(spec,
            Sort.by(Sort.Order.desc("year"), Sort.Order.desc("month"), Sort.Order.asc("currency")));

        Map<String, List<MonthlyExchangeRate>> grouped = all.stream()
            .collect(Collectors.groupingBy(m -> m.getYear() + "-" + m.getMonth()));

        List<MonthlyExchangeRateSummaryDto> summaries = new ArrayList<>();
        for (List<MonthlyExchangeRate> rows : grouped.values()) {
            MonthlyExchangeRate first = rows.get(0);
            Optional<LocalDateTime> maxAt = rows.stream()
                .map(MonthlyExchangeRate::getMaintainedAt)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder());
            Optional<String> who = rows.stream()
                .map(MonthlyExchangeRate::getMaintainedBy)
                .filter(Objects::nonNull)
                .findFirst();
            summaries.add(new MonthlyExchangeRateSummaryDto(
                first.getYear(),
                first.getMonth(),
                rows.size(),
                who.orElse(null),
                maxAt.orElse(null)
            ));
        }
        summaries.sort(
            Comparator.comparing(MonthlyExchangeRateSummaryDto::getYear, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(MonthlyExchangeRateSummaryDto::getMonth, Comparator.nullsLast(Comparator.reverseOrder()))
        );

        int start = (int) pageable.getOffset();
        int total = summaries.size();
        if (start >= total) {
            return new PageImpl<>(List.of(), pageable, total);
        }
        int end = Math.min(start + pageable.getPageSize(), total);
        return new PageImpl<>(summaries.subList(start, end), pageable, total);
    }

    @Transactional(readOnly = true)
    public List<BizDict> listEnabledCurrencyDicts() {
        return bizDictRepository.findByDictionary(SystemConstants.DICTIONARY_CURRENCY).stream()
            .filter(d -> d.getStatus() == BizDictStatus.ENABLED)
            .sorted(Comparator.comparing(BizDict::getCode, Comparator.nullsLast(String::compareTo)))
            .toList();
    }
}
