package com.motiveschina.erp.domain.develop.receive;

import com.motiveschina.erp.domain.develop.order.SampleOrder;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import static jakarta.persistence.FetchType.LAZY;

@Entity
@Table(name = "sample_order_receipt")
@Getter
@Setter
@FieldNameConstants
public class SampleOrderReceipt extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "sample_order_id", nullable = false)
    private SampleOrder sampleOrder;

    @Column(name = "receipt_date")
    private java.time.LocalDate receiptDate;

    @Column(name = "warehouse", length = 100)
    private String warehouse;

    @Column(name = "remark", length = 2000)
    private String remark;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private SampleOrderReceiptStatus status = SampleOrderReceiptStatus.DRAFT;

    @Column(name = "quantity")
    private Integer quantity;
}
