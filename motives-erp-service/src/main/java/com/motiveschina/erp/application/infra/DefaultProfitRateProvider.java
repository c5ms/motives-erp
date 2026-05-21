package com.motiveschina.erp.application.infra;

import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.profit.*;
import com.motiveschina.erp.domain.sys.user.identity.DingDept;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

/**
 * 默认利润率提供者实现
 * <p>
 * 职责：从数据库查询利润率配置，按时间段匹配
 * </p>
 *
 * <h3>业务规则</h3>
 * <ul>
 *   <li>规则：时间段匹配（生效日期 <= 查询日期 <= 失效日期）</li>
 *   <li>规则：部门可为空，表示适用于所有部门</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class DefaultProfitRateProvider implements ProfitRateProvider {

    private final ProfitRateRepository profitRateRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<ProfitRate> find(Customer customer, DingDept department, GoodType goodType, LocalDate date) {
        if (customer == null || goodType == null || date == null) {
            return Optional.empty();
        }
        // 规则：时间段匹配（生效日期 <= 查询日期 <= 失效日期）
        return profitRateRepository.findByCustomerIdAndEffectiveDateAndGoodType(customer.getId(), date, goodType);
    }
}