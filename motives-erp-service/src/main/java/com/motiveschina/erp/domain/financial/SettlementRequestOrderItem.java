package com.motiveschina.erp.domain.financial;


import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "settlement_request_order_item")
@Getter
@Setter
@FieldNameConstants
public class SettlementRequestOrderItem extends AbstractDomainRoot {

    /**
     * 待结算需求
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settlement_order_id")
    private SettlementRequestOrder settlementRequestOrder;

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


    /**
     * 扣补款费用明细
     */
    @OneToMany(mappedBy = "settlementRequestOrderItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SettlementRequestOrderFeeDetail> feeDetails = Lists.newArrayList();

}
