package com.motiveschina.erp.domain.sys.tax;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 税率配置实体。
 * <p>
 * 按国家和时间段维护税率数据，支持基础税率（每国家一个）和附加税率（每国家多个）。
 * 用于出运阶段税金计算。
 * </p>
 *
 * <h3>核心概念</h3>
 * <ul>
 *   <li>基础税率：国家的关税等主要税率，每个时间段+国家只有一个</li>
 *   <li>附加税率：增值税、消费税等，每个时间段+国家可有多个</li>
 *   <li>总税率：Σ(rate)，用于税金计算</li>
 * </ul>
 *
 * <h3>业务规则</h3>
 * <ul>
 *   <li>税率必须大于等于0</li>
 *   <li>失效日期必须大于等于生效日期</li>
 *   <li>同一国家+税种的时间段不可重叠</li>
 * </ul>
 */
@Entity
@Table(
    name = "sys_monthly_tax_rate",
    uniqueConstraints = @UniqueConstraint(columnNames = {"country", "tax_type", "effective_date", "expiry_date"})
)
@Getter
@Setter
@FieldNameConstants
public class MonthlyTaxRate extends AbstractDomainRoot {

    /**
     * 国家编码（如 USA、CHN）
     */
    @Column(name = "country", length = 20, nullable = false)
    private String country;

    /**
     * 税种类型（BASE-基础税率/ADDITIONAL-附加税率）
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "tax_category", length = 20, nullable = false)
    private TaxCategory taxCategory;

    /**
     * 税种名称（如：关税、增值税、消费税）
     */
    @Column(name = "tax_type", length = 50, nullable = false)
    private String taxType;

    /**
     * 税率（小数，如 0.13 表示 13%）
     */
    @Column(name = "rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE, nullable = false)
    private BigDecimal rate;

    /**
     * 生效日期
     */
    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    /**
     * 失效日期
     */
    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    public void validate() {
        AssertionUtils.must(rate != null && rate.compareTo(BigDecimal.ZERO) >= 0, "税率必须大于等于0");
        AssertionUtils.must(effectiveDate != null, "生效日期不能为空");
        AssertionUtils.must(expiryDate != null, "失效日期不能为空");
        AssertionUtils.must(expiryDate.compareTo(effectiveDate) >= 0, "失效日期必须大于等于生效日期");
        AssertionUtils.must(country != null && !country.isEmpty(), "国家不能为空");
        AssertionUtils.must(taxType != null && !taxType.isEmpty(), "税种名称不能为空");
    }
}
