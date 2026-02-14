package com.motiveschina.erp.domain.financial;


import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "settlement_request_item")
@Getter
@Setter
@FieldNameConstants
public class SettlementRequestItem extends AbstractDomainRoot {

    /**
     * 待结算需求
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settlement_id")
    private SettlementRequest settlementRequest;

    /**
     * 大货订单号
     */
    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    /**
     * 采购明细ID
     */
    @Column(name = "purchase_item_id")
    private Long purchaseItemId;


    /**
     * 生产明细ID
     */
    @Column(name = "production_item_id")
    private Long productionItemId;

    /**
     * 出运明细ID
     */
    @Column(name = "delivery_item_id")
    private Long deliveryItemId;


    /**
     * 已结算数量
     */
    @Column(name = "settled_quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settledQuantity = BigDecimal.ZERO;

    /**
     * 已结算金额
     */
    @Column(name = "settled_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settledAmount = BigDecimal.ZERO;

}
