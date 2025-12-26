package com.motiveschina.erp.domain.purchase;


import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "purchase_contract_other_fee")
@Getter
@Setter
@FieldNameConstants
public class PurchaseContractItemFee extends AbstractDomainRoot {

    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_contract_item_id", nullable = false)
    private PurchaseContractItem purchaseContractItem;

    /**
     * 费用类型
     */
    @Column(name = "fee_type", length = 50)
    private String feeType;

    /**
     * 费用金额
     */
    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount = BigDecimal.ZERO;

    /**
     * 费用说明
     */
    @Column(name = "other_fee_desc", length = 500)
    private String otherFeeDesc;

}
