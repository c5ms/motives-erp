package com.motiveschina.erp.domain.plan.delivery;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "delivery_schedule_item")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class DeliveryScheduleItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_item_id", nullable = false)
    private DeliveryPlanItem planItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    private DeliverySchedule schedule;

    @Column(name = "sales_order_item_id", nullable = false)
    private Long salesOrderItemId;

    @Column(name = "schedule_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(name = "freight_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal freightUnitPrice;

    public DeliveryScheduleItem forPlanItem(DeliveryPlanItem planItem) {
        this.planItem = planItem;
        this.salesOrderItemId = planItem.getSalesOrderItemId();
        return this;
    }

    public DeliveryScheduleItem withQuantity(BigDecimal quantity) {
        this.quantity = quantity != null ? quantity : BigDecimal.ZERO;
        return this;
    }

    public DeliveryScheduleItem withFreightUnitPrice(BigDecimal freightUnitPrice) {
        this.freightUnitPrice = freightUnitPrice;
        return this;
    }

}

