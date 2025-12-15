package com.motiveschina.erp.domain.financial;


import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import java.math.BigDecimal;

@Entity
@Table(name = "settlement_item")
@Getter
@Setter
@FieldNameConstants
public class SettlementItem extends AbstractDomainRoot {

    /**
     * 待结算项
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settlement_id", nullable = false)
    private Settlement settlement;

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
     * 已结算数量
     */
    @Column(name = "settled_quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settledQuantity = BigDecimal.ZERO;

}
