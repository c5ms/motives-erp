package com.motiveschina.erp.domain.sys.profit;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.GoodType;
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
 * 职责：按时间段、部门、业务类型管理客户的利润率
 * </p>
 *
 * <h3>核心概念</h3>
 * <ul>
 *   <li>利润率：利润占售价的比例，用户输入（范围：0%~99%）</li>
 *   <li>成本率：成本占售价的比例，系统自动计算（公式：成本率 = 1 - 利润率）</li>
 *   <li>售价计算：售价 = 成本价 / (1 - 利润率) = 成本价 / 成本率</li>
 *   <li>业务类型：成衣（BULK）、物料（MATERIAL）</li>
 *   <li>时间段管理：同一客户+部门+业务类型不同时间段可设置不同利润率，时间段不可重叠</li>
 * </ul>
 *
 * <h3>业务规则</h3>
 * <ul>
 *   <li>规则：利润率必须大于0且严格小于100%（数学限制）</li>
 *   <li>规则：失效日期必须大于等于生效日期</li>
 *   <li>规则：同一客户+部门+业务类型的时间段不可重叠</li>
 *   <li>规则：成本率自动计算，无需用户输入</li>
 * </ul>
 *
 * <h3>公式锚点</h3>
 * <ul>
 *   <li>公式：成本率 = 1 - 利润率</li>
 *   <li>公式：售价 = 成本价 / 成本率</li>
 *   <li>公式：出运台账单价 = 结算单价 / 成本率</li>
* <li>公式：报关单价 = 成本单价 ÷ 成本率（成衣，成本单价已转美元）或 成本单价 ÷ 汇率 ÷ 成本率（物料）</li>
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
    @Column(name = "good_type", length = 20, nullable = false)
    private GoodType goodType;

    /**
     * 利润率（用户输入）
     * 业务含义：利润占售价的比例
     * 范围：0% < 利润率 < 100%（严格小于）
     */
    @Column(name = "profit_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE, nullable = false)
    private BigDecimal profitRate;

    /**
     * 成本率（系统自动计算）
     * 业务含义：成本占售价的比例
     * 公式：成本率 = 1 - 利润率
     */
    @Column(name = "cost_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE, nullable = false)
    private BigDecimal costRate;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 验证利润率配置
     * 场景：保存前校验
     */
    public void validate() {
        AssertionUtils.must(profitRate != null && profitRate.compareTo(BigDecimal.ZERO) > 0, "利润率必须大于0");
        // 规则：利润率必须严格小于100%（数学限制）
        AssertionUtils.must(profitRate != null && profitRate.compareTo(BigDecimal.ONE) < 0, "利润率必须小于100%");
        AssertionUtils.must(effectiveDate != null, "生效日期不能为空");
        AssertionUtils.must(expiryDate != null, "失效日期不能为空");
        // 规则：失效日期必须大于等于生效日期
        AssertionUtils.must(!expiryDate.isBefore(effectiveDate), "失效日期必须大于等于生效日期");
        AssertionUtils.must(goodType != null, "货物类型不能为空");
        // 公式：成本率 = 1 - 利润率
        this.costRate = BigDecimal.ONE.subtract(profitRate);
    }

    /**
     * 判断指定日期是否在有效时间段内
     * 场景：查询利润率配置时，判断时间段是否匹配
     */
    public boolean isEffectiveAt(LocalDate date) {
        if (date == null) return false;
        return !date.isBefore(effectiveDate) && !date.isAfter(expiryDate);
    }
}
