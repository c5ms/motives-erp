package com.motiveschina.erp.domain.customer;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 客户加价系数
 * <p>
 * 职责：按时间段管理外贸客户的加价系数
 * </p>
 *
 * <h3>核心概念</h3>
 * <ul>
 *   <li>加价系数：物料出口时，出运台账单价 = 结算单价 / 加价系数</li>
 *   <li>时间段管理：同一客户不同时间段可设置不同系数，时间段不可重叠</li>
 * </ul>
 *
 * <h3>业务规则</h3>
 * <ul>
 *   <li>系数值必须大于0</li>
 *   <li>失效日期必须大于等于生效日期</li>
 *   <li>同一客户的时间段不可重叠</li>
 * </ul>
 */
@Getter
@Setter
@Entity
@Table(name = "customer_markup_coefficient")
@FieldNameConstants
public class CustomerMarkupCoefficient extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "coefficient", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE, nullable = false)
    private BigDecimal coefficient;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "remark", length = 500)
    private String remark;

    public void validate() {
        AssertionUtils.must(coefficient != null && coefficient.compareTo(BigDecimal.ZERO) > 0, "加价系数必须大于0");
        AssertionUtils.must(coefficient != null && coefficient.compareTo(BigDecimal.ONE) <= 0, "加价系数不能超过1");
        AssertionUtils.must(effectiveDate != null, "生效日期不能为空");
        AssertionUtils.must(expiryDate != null, "失效日期不能为空");
        AssertionUtils.must(expiryDate.compareTo(effectiveDate) >= 0, "失效日期必须大于等于生效日期");
    }

    public boolean isEffectiveAt(LocalDate date) {
        if (date == null) return false;
        return !date.isBefore(effectiveDate) && !date.isAfter(expiryDate);
    }
}