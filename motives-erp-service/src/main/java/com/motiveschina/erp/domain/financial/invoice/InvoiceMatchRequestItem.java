package com.motiveschina.erp.domain.financial.invoice;

import com.google.common.collect.Lists;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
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

    @Column(name = "purchase_settlement_id")
    private Long settlementId;

    @Column(name = "material_receipt_id")
    private Long materialReceiptId;

    @Column(name = "material_batch_id")
    private Long materialBatchId;

    @OneToMany(mappedBy = "matchItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceUsageDetail> invoiceDetails = Lists.newArrayList();

}

