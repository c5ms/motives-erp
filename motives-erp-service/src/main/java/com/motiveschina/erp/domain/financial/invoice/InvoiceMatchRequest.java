package com.motiveschina.erp.domain.financial.invoice;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "invoice_match_request")
@Getter
@Setter
@FieldNameConstants
public class InvoiceMatchRequest extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "settlement_total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settlementTotalAmount = BigDecimal.ZERO;

    /**
     * 发票总金额
     */
    @Column(name = "invoice_total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal invoiceTotalAmount = BigDecimal.ZERO;

    /**
     * 已匹配发票总额
     */
    @Column(name = "matched_invoice_total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal matchedInvoiceTotalAmount = BigDecimal.ZERO;

    @Column(name = "invoice_ids", columnDefinition = "JSON")
    @Type(JsonType.class)
    private List<Long> invoiceIds = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private InvoiceMatchRequestStatus status = InvoiceMatchRequestStatus.DRAFT;

    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 32)
    private List<InvoiceMatchRequestItem> items = Lists.newArrayList();

    public boolean removeInvoiceId(Long invoiceId) {
        if (invoiceIds == null || invoiceIds.isEmpty()) {
            return false;
        }
        return invoiceIds.removeIf(i -> i != null && Objects.equals(i, invoiceId));
    }

    public void summaryMatchedInvoiceAmount() {
        BigDecimal total = BigDecimal.ZERO;
        if (items == null || items.isEmpty()) {
            this.matchedInvoiceTotalAmount = total;
            return;
        }
        for (InvoiceMatchRequestItem item : items) {
            if (item == null || item.getInvoiceDetails() == null || item.getInvoiceDetails().isEmpty()) {
                continue;
            }
            for (InvoiceUsageDetail detail : item.getInvoiceDetails()) {
                if (detail == null || detail.getUsedAmountWithTax() == null) {
                    continue;
                }
                total = total.add(detail.getUsedAmountWithTax());
            }
        }
        this.matchedInvoiceTotalAmount = total;
    }
}
