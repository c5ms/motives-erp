package com.motiveschina.erp.domain.purchase.order;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "purchase_order_fee")
@Getter
@Setter
@FieldNameConstants
public class PurchaseOrderFee extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id")
    private PurchaseOrder purchaseOrder;

    @Column(name = "fee_type", length = 50)
    private String feeType;

    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(name = "is_settled", columnDefinition = "boolean default false")
    private Boolean isSettled = false;

    @Column(name = "remark", length = 500)
    private String remark;
}
