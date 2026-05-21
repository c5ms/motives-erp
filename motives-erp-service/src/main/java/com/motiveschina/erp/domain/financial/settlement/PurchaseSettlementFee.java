package com.motiveschina.erp.domain.financial.settlement;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "purchase_settlement_fee")
@Getter
@Setter
@FieldNameConstants
public class PurchaseSettlementFee extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_settlement_id")
    private PurchaseSettlement purchaseSettlement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_receipt_id")
    private MaterialReceipt materialReceipt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    private MaterialBatch materialBatch;

    @Column(name = "fee_type", length = 50)
    private String feeType;

    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(name = "remark", length = 500)
    private String remark;
}
