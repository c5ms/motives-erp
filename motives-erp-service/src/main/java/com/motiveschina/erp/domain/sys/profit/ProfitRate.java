package com.motiveschina.erp.domain.sys.profit;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.user.identity.DingDept;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 利润率配置
 * <p>
 * 职责：按时间段、部门、业务类型管理客户的利润率（成本率）
 * </p>
 *
 * <h3>核心概念</h3>
 * <ul>
 *   <li>成本率：物料出口时，出运台账单价 = 结算单价 / 成本率</li>
 *   <li>业务类型：成衣（BULK）、物料（MATERIAL）</li>
 *   <li>时间段管理：同一客户+部门+业务类型不同时间段可设置不同成本率，时间段不可重叠</li>
 * </ul>
 *
 * <h3>业务规则</h3>
 * <ul>
 *   <li>成本率必须大于0且不超过1</li>
 *   <li>失效日期必须大于等于生效日期</li>
 *   <li>同一客户+部门+业务类型的时间段不可重叠</li>
 * </ul>
 */
@Getter
@Setter
@Entity
@Table(name = "profit_rate")
@FieldNameConstants
public class ProfitRate extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private DingDept department;

    @Enumerated(EnumType.STRING)
    @Column(name = "biz_type", length = 20, nullable = false)
    private ProfitRateBizType bizType;

    @Column(name = "cost_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE, nullable = false)
    private BigDecimal costRate;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "remark", length = 500)
    private String remark;

    public void validate() {
        AssertionUtils.must(costRate != null && costRate.compareTo(BigDecimal.ZERO) > 0, "成本率必须大于0");
        AssertionUtils.must(costRate != null && costRate.compareTo(BigDecimal.ONE) <= 0, "成本率不能超过1");
        AssertionUtils.must(effectiveDate != null, "生效日期不能为空");
        AssertionUtils.must(expiryDate != null, "失效日期不能为空");
        AssertionUtils.must(expiryDate.compareTo(effectiveDate) >= 0, "失效日期必须大于等于生效日期");
        AssertionUtils.must(bizType != null, "业务类型不能为空");
    }

    public boolean isEffectiveAt(LocalDate date) {
        if (date == null) return false;
        return !date.isBefore(effectiveDate) && !date.isAfter(expiryDate);
    }
}
