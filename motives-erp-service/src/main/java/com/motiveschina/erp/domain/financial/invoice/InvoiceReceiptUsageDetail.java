package com.motiveschina.erp.domain.financial.invoice;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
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

    @Column(name = "material_purchase_settlement_id")
    private Long materialPurchaseSettlementId;

    @Column(name = "material_purchase_receipt_id")
    private Long materialPurchaseReceiptId;

    @Column(name = "material_purchase_receipt_item_id")
    private Long materialPurchaseReceiptItemId;

    /** 使用发票金额(含税) */
    @Column(name = "used_amount_with_tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal usedAmountWithTax;
}

