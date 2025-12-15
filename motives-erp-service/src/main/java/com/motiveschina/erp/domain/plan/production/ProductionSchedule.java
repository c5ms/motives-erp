package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * 排产记录
 * <p>
 * 记录排产信息。
 */
@Entity
@Table(name = "production_schedule")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionSchedule {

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
     * 排产数量
     */
    @Column(name = "schedule_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    /**
     * 创建排产记录
     *
     * @param requirement 生产需求
     * @param quantity    排产数量
     */
    public static ProductionSchedule of(ProductionRequirement requirement, BigDecimal quantity) {
        var schedule = new ProductionSchedule();
        schedule.requirement = requirement;
        schedule.quantity = quantity != null ? quantity : BigDecimal.ZERO;
        return schedule;
    }
}
