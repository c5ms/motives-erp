package com.motiveschina.erp.domain.financial.invoice;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "invoice_receipt_usage_detail")
public class InvoiceReceiptUsageDetail extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    @Column(name = "purchase_settlement_id")
    private Long settlementId;

    @Column(name = "material_receipt_id")
    private Long materialReceiptId;

    @Column(name = "material_batch_id")
    private Long materialBatchId;

    /**
     * 使用发票金额(含税)
     */
    @Column(name = "used_amount_with_tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal usedAmountWithTax;
}

