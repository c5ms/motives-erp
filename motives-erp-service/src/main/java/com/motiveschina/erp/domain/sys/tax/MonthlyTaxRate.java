package com.motiveschina.erp.domain.sys.tax;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 税率配置实体。
 * <p>
 * 按国家和时间段维护税率数据，税率明细以JSON数组形式保存。
 * 用于出运阶段税金计算。
 * </p>
 *
 * <h3>核心概念</h3>
 * <ul>
 *   <li>税率明细：包含税种名称和税率</li>
 *   <li>总税率：Σ(rate)，用于税金计算</li>
 * </ul>
 *
 * <h3>业务规则</h3>
 * <ul>
 *   <li>税率必须大于等于0</li>
 *   <li>失效日期必须大于等于生效日期</li>
 *   <li>同一国家的时间段不可重叠</li>
 *   <li>至少包含一条税率明细</li>
 * </ul>
 */
@Entity
@Table(
    name = "sys_monthly_tax_rate",
    uniqueConstraints = @UniqueConstraint(columnNames = {"country", "effective_date", "expiry_date"})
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
     * 税率明细列表（JSON）
     */
    @Type(JsonType.class)
    @Column(name = "rates", columnDefinition = "JSON")
    private List<TaxRateItem> rates = new ArrayList<>();

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    public void validate() {
        AssertionUtils.must(country != null && !country.isEmpty(), "国家不能为空");
        AssertionUtils.must(effectiveDate != null, "生效日期不能为空");
        AssertionUtils.must(expiryDate != null, "失效日期不能为空");
        AssertionUtils.must(expiryDate.compareTo(effectiveDate) >= 0, "失效日期必须大于等于生效日期");
        AssertionUtils.must(rates != null && !rates.isEmpty(), "税率明细不能为空");
        for (TaxRateItem item : rates) {
            AssertionUtils.must(item.getTaxType() != null && !item.getTaxType().isEmpty(), "税种名称不能为空");
            AssertionUtils.must(item.getRate() != null && item.getRate().compareTo(BigDecimal.ZERO) >= 0, "税率必须大于等于0");
        }
    }

    public BigDecimal getTotalRate() {
        if (rates == null || rates.isEmpty()) return BigDecimal.ZERO;
        return rates.stream()
            .map(TaxRateItem::getRate)
            .filter(r -> r != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}