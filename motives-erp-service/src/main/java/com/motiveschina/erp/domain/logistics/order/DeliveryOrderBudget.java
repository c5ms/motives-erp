package com.motiveschina.erp.domain.logistics.order;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * 货运单预算
 */
@Table(name = "delivery_order_budget")
@Entity
@Getter
@Setter
@FieldNameConstants
public class DeliveryOrderBudget extends AbstractDomainRoot {

    // 货运单
    @ManyToOne
    @JoinColumn(name = "delivery_order_id")
    private DeliveryOrder deliveryOrder;

    // 费用类型
    @Column(name = "fee_type")
    private String feeType;

    // 币种
    @Column(name = "currency", length = 20)
    private String currency;

    // 预计金额
    @Column(name = "expected_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal expectedAmount;

    // 备注
    @Column(name = "remark")
    private String remark;

    // 订单状态
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private DeliveryOrderBudgetStatus status = DeliveryOrderBudgetStatus.DRAFT;

    public void submit() {
        AssertionUtils.must(this.status == DeliveryOrderBudgetStatus.DRAFT, "物流预计费用状态无效");
        this.status = DeliveryOrderBudgetStatus.EFFECTIVE;
    }

    public void revoke() {
        AssertionUtils.must(this.status == DeliveryOrderBudgetStatus.EFFECTIVE, "物流预计费用状态无效");
        this.status = DeliveryOrderBudgetStatus.REVOKED;
    }
}
