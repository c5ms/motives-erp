package com.motiveschina.erp.domain.sys.tariff;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 关税税率配置实体。
 * <p>
 * 每条记录代表一个国家在某时间段的一个税种税率。
 * 用于出运阶段税金计算。
 * </p>
 *
 * <h3>业务规则</h3>
 * <ul>
 *   <li>税率必须大于等于0</li>
 *   <li>失效日期必须大于等于生效日期</li>
 *   <li>同一国家、时间段、税种的组合不可重复</li>
 * </ul>
 */
@Entity
@Table(
    name = "sys_tariff_rate",
    uniqueConstraints = @UniqueConstraint(columnNames = {"country", "effective_date", "expiry_date", "tax_type"})
)
@Getter
@Setter
@FieldNameConstants
public class TariffRate extends AbstractDomainRoot {

    /**
     * 国家编码（如 USA、CHN）
     */
    @Column(name = "country", length = 20, nullable = false)
    private String country;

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
     * 税种名称（如：关税、增值税、消费税）
     */
    @Column(name = "tax_type", length = 50, nullable = false)
    private String taxType;

    /**
     * 税率（小数，如 0.13 表示 13%）
     */
    @Column(name = "rate", nullable = false)
    private BigDecimal rate;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    public void validate() {
        AssertionUtils.must(country != null && !country.isEmpty(), "国家不能为空");
        AssertionUtils.must(effectiveDate != null, "生效日期不能为空");
        AssertionUtils.must(expiryDate != null, "失效日期不能为空");
        AssertionUtils.must(!expiryDate.isBefore(effectiveDate), "失效日期必须大于等于生效日期");
        AssertionUtils.must(taxType != null && !taxType.isEmpty(), "税种名称不能为空");
        AssertionUtils.must(rate != null && rate.compareTo(BigDecimal.ZERO) >= 0, "税率必须大于等于0");
    }
}
