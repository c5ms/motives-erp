package com.motiveschina.erp.domain.purchasev2;


import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "purchase_other_fee")
@Getter
@Setter
@FieldNameConstants
public class PurchaseOtherFee extends AbstractDomainRoot {

    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    /**
     * 采购合同
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_contract_id", nullable = false)
    private PurchaseContract purchaseContract;

    /**
     * 费用类型
     */
    @Column(name = "fee_type", length = 50)
    private String feeType;

    /**
     * 其他费用
     */
    @Column(name = "other_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal otherFee = BigDecimal.ZERO;

    /**
     * 费用说明
     */
    @Column(name = "other_fee_desc", length = 500)
    private String otherFeeDesc;

}
