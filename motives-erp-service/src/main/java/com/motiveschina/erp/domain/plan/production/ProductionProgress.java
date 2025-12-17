package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 报工记录
 * <p>
 * 记录工厂在生产过程中报告的实际生产进度。
 */
@Entity
@Table(name = "production_progress")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 生产需求
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_item_id", nullable = false)
    private ProductionRequirement requirement;

    /**
     * 生产数量
     */
    @Column(name = "production_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    /**
     * 报工日期
     */
    @Column(name = "report_date", nullable = false)
    private LocalDate reportDate;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 创建报工记录
     *
     * @param requirement 生产需求
     * @param quantity   生产数量
     * @param reportDate 报工日期
     */
    public static ProductionProgress of(ProductionRequirement requirement, BigDecimal quantity, LocalDate reportDate) {
        var report = new ProductionProgress();
        report.requirement = requirement;
        report.quantity = quantity != null ? quantity : BigDecimal.ZERO;
        report.reportDate = reportDate != null ? reportDate : LocalDate.now();
        return report;
    }
}
