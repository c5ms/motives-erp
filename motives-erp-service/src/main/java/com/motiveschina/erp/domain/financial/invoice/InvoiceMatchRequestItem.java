package com.motiveschina.erp.domain.financial.invoice;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.google.common.collect.Lists;
import jakarta.persistence.Column;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "invoice_match_request_item")
public class InvoiceMatchRequestItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_match_request_id", nullable = false)
    private InvoiceMatchRequest request;

    @Column(name = "material_purchase_settlement_id")
    private Long materialPurchaseSettlementId;

    @Column(name = "material_purchase_receipt_id")
    private Long materialPurchaseReceiptId;

    @Column(name = "material_purchase_receipt_item_id")
    private Long materialPurchaseReceiptItemId;

    @OneToMany(mappedBy = "matchItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceUsageDetail> invoiceDetails = Lists.newArrayList();

}

