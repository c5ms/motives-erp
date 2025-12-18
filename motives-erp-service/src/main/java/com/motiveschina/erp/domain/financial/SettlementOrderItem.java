package com.motiveschina.erp.domain.financial;


import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "settlement_order_item")
@Getter
@Setter
@FieldNameConstants
public class SettlementOrderItem extends AbstractDomainRoot {

    /**
     * 待结算项
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settlement_order_id", nullable = false)
    private SettlementOrder settlementOrder;

    /**
     * 销售订单号
     */
    @Column(name = "sales_order_id")
    private Long salesOrderId;

    /**
     * 采购明细ID
     */
    @Column(name = "purchase_order_item_id")
    private Long purchaseOrderItemId;


    /**
     * 生产明细ID
     */
    @Column(name = "production_order_item_id")
    private Long productionOrderItemId;

    /**
     * 出运明细ID
     */
    @Column(name = "delivery_order_item_id")
    private Long deliveryOrderItemId;

    /**
     * 结算单价
     */
    @Column(name = "price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal price = BigDecimal.ZERO;

    /**
     * 结算数量
     */
    @Column(name = "quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    /**
     * 总金额
     */
    @Column(name = "totalAmount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /**
     * 备注
     */
    @Column(name = "remark", length = 200)
    private String remark;

}
