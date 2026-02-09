package com.motiveschina.erp.domain.financial;


import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "settlement_request_order_fee_detail")
@Getter
@Setter
@FieldNameConstants
public class SettlementRequestOrderFeeDetail extends AbstractDomainRoot {


    /**
     * 订单物料ID
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settlement_order_item_id")
    private SettlementRequestOrderItem settlementRequestOrderItem;

    /**
     * 结算单ID
     */
    @Column(name = "settlement_order_id")
    private Long settlementOrderId;

    /**
     * 大货订单号
     */
    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    /**
     * 费用类型
     */
    @Column(name = "name", length = 50)
    private String name;

    /**
     * 扣补款类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 20)
    private SettlementRequestOrderFeeDetailType type;

    /**
     * 费用
     */
    @Column(name = "fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal fee = BigDecimal.ZERO;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

}
