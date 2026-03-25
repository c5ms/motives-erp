package com.motiveschina.erp.domain.financial;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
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

    /** 入库总金额 */
    @Column(name = "receipt_total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal receiptTotalAmount = BigDecimal.ZERO;

    /** 发票总金额 */
    @Column(name = "invoice_total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal invoiceTotalAmount = BigDecimal.ZERO;

    @Column(name = "invoice_ids", columnDefinition = "JSON")
    @Type(JsonType.class)
    private List<Long> invoiceIds = new ArrayList<>();

    /** settlement_request_item.id 列表 */
    @Column(name = "settlement_item_ids", columnDefinition = "JSON")
    @Type(JsonType.class)
    private List<Long> settlementItemIds = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private InvoiceMatchRequestStatus status = InvoiceMatchRequestStatus.DRAFT;

    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 32)
    private List<InvoiceMatchRequestItem> items = Lists.newArrayList();
}
