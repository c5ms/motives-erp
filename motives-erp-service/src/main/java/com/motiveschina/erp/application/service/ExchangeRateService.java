package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.common.SystemConstants;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.command.ExchangeRateMaintainCommand;
import com.motiveschina.erp.application.model.dto.ExchangeRateDto;
import com.motiveschina.erp.application.model.dto.ExchangeRateMonthDto;
import com.motiveschina.erp.application.model.dto.ExchangeRateSummaryDto;
import com.motiveschina.erp.domain.core.model.Money;
import com.motiveschina.erp.domain.sys.dictionary.BizDict;
import com.motiveschina.erp.domain.sys.dictionary.BizDictRepository;
import com.motiveschina.erp.domain.sys.dictionary.BizDictStatus;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRate;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRateRepository;
import com.motiveschina.erp.domain.sys.user.context.CurrentUser;
import com.motiveschina.erp.framework.core.BusinessException;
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
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExchangeRateService {

    private final ExchangeRateRepository exchangeRateRepository;
    private final BizDictRepository bizDictRepository;

    @Transactional(rollbackFor = Exception.class)
    public ExchangeRateMonthDto maintain(ExchangeRateMaintainCommand command) {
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
        CurrentUser user = ServiceUtils.getCurrentUser();

        for (BizDict d : enabledCurrencies) {
            String code = d.getCode();
            BigDecimal rate = Money.USD.equals(code) ? BigDecimal.ONE : input.get(code);
            AssertionUtils.must(
                rate != null && rate.compareTo(BigDecimal.ZERO) > 0,
                "请填写币种 " + code + " 的汇率"
            );
        }

        List<ExchangeRate> existing = exchangeRateRepository.findByYearAndMonthOrderByCurrencyAsc(
            command.getYear(), command.getMonth());
        Map<String, ExchangeRate> byCurrency = existing.stream()
            .collect(Collectors.toMap(ExchangeRate::getCurrency, e -> e, (a, b) -> a));

        for (BizDict d : enabledCurrencies) {
            String code = d.getCode();
            BigDecimal rate = Money.USD.equals(code) ? BigDecimal.ONE : input.get(code);
            ExchangeRate row = byCurrency.get(code);
            if (row == null) {
                row = new ExchangeRate();
                row.setYear(command.getYear());
                row.setMonth(command.getMonth());
                row.setCurrency(code);
            }
            row.setRate(rate);
            row.setMaintainedBy(user.getName());
            row.setMaintainedAt(now);
            exchangeRateRepository.save(row);
        }

        return getByYearMonth(command.getYear(), command.getMonth());
    }

    @Transactional(rollbackFor = Exception.class)
    public ExchangeRateMonthDto copyFromLastMonth(int year, int month) {
        final int maxMonthsBack = 24;
        YearMonth target = YearMonth.of(year, month);
        YearMonth cursor = target.minusMonths(1);
        LocalDateTime now = LocalDateTime.now();
        String user = ServiceUtils.getCurrentUser().getName();

        for (int i = 0; i < maxMonthsBack; i++) {
            if (exchangeRateRepository.existsByYearAndMonth(cursor.getYear(), cursor.getMonthValue())) {
                List<ExchangeRate> src = exchangeRateRepository.findByYearAndMonthOrderByCurrencyAsc(
                    cursor.getYear(), cursor.getMonthValue());
                exchangeRateRepository.deleteByYearAndMonth(year, month);
                for (ExchangeRate s : src) {
                    ExchangeRate n = new ExchangeRate();
                    n.setYear(year);
                    n.setMonth(month);
                    n.setCurrency(s.getCurrency());
                    n.setRate(s.getRate());
                    n.setMaintainedBy(user);
                    n.setMaintainedAt(now);
                    exchangeRateRepository.save(n);
                }
                return getByYearMonth(year, month);
            }
            cursor = cursor.minusMonths(1);
        }
        throw BusinessException.of("没有可复制的历史汇率");
    }

    @Transactional(readOnly = true)
    public ExchangeRateMonthDto getByYearMonth(int year, int month) {
        List<ExchangeRate> rows = exchangeRateRepository.findByYearAndMonthOrderByCurrencyAsc(year, month);
        ExchangeRateMonthDto dto = new ExchangeRateMonthDto();
        dto.setYear(year);
        dto.setMonth(month);
        for (ExchangeRate r : rows) {
            ExchangeRateDto line = new ExchangeRateDto();
            line.setId(r.getId());
            line.setCurrency(r.getCurrency());
            line.setRate(r.getRate());
            dto.getRates().add(line);
        }
        return dto;
    }

    @Transactional(readOnly = true)
    public Page<ExchangeRateSummaryDto> listMonthSummaries(Integer year, Integer month, Pageable pageable) {
        Specification<ExchangeRate> spec = Specifications.query(ExchangeRate.class)
            .and(year != null, (root, q, b) -> b.equal(root.get("year"), year))
            .and(month != null, (root, q, b) -> b.equal(root.get("month"), month))
            .getSpec();
        List<ExchangeRate> all = exchangeRateRepository.findAll(spec,
            Sort.by(Sort.Order.desc("year"), Sort.Order.desc("month"), Sort.Order.asc("currency")));

        Map<String, List<ExchangeRate>> grouped = all.stream()
            .collect(Collectors.groupingBy(m -> m.getYear() + "-" + m.getMonth()));

        List<ExchangeRateSummaryDto> summaries = new ArrayList<>();
        for (List<ExchangeRate> rows : grouped.values()) {
            ExchangeRate first = rows.get(0);
            Optional<LocalDateTime> maxAt = rows.stream()
                .map(ExchangeRate::getMaintainedAt)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder());
            Optional<String> who = rows.stream()
                .map(ExchangeRate::getMaintainedBy)
                .filter(Objects::nonNull)
                .findFirst();
            summaries.add(new ExchangeRateSummaryDto(
                first.getYear(),
                first.getMonth(),
                rows.size(),
                who.orElse(null),
                maxAt.orElse(null)
            ));
        }
        summaries.sort(
            Comparator.comparing(ExchangeRateSummaryDto::getYear, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(ExchangeRateSummaryDto::getMonth, Comparator.nullsLast(Comparator.reverseOrder()))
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
