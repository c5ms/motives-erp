package com.motiveschina.erp.domain.plan.delivery;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * 出货记录
 * <p>
 * 记录出货信息。
 */
@Entity
@Table(name = "delivery_record")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class DeliveryRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 出货需求
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requirement_id", nullable = false)
    private DeliveryRequirement requirement;

    /**
     * 出货数量
     */
    @Column(name = "delivery_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    /**
     * 创建出货记录
     *
     * @param requirement 出货需求
     * @param quantity    出货数量
     */
    public static DeliveryRecord of(DeliveryRequirement requirement, BigDecimal quantity) {
        var record = new DeliveryRecord();
        record.requirement = requirement;
        record.quantity = quantity != null ? quantity : BigDecimal.ZERO;
        return record;
    }
}
