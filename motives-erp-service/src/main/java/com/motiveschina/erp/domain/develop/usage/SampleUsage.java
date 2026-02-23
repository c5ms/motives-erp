package com.motiveschina.erp.domain.develop.usage;

import com.motiveschina.erp.domain.develop.order.SampleOrder;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDate;

import static jakarta.persistence.FetchType.LAZY;

//样衣领用单
@Entity
@Table(name = "sample_usage")
@Getter
@Setter
@FieldNameConstants
public class SampleUsage extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "sample_order_id")
    private SampleOrder sampleOrder;

    @Column(name = "quantity")
    private Integer quantity;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", length = 30)
    private SampleUsagePurpose purpose;

    @Column(name = "destination", length = 500)
    private String destination;

    @Column(name = "style_name", length = 200)
    private String styleName;

    @Column(name = "issue_date")
    private LocalDate issueDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private SampleUsageStatus status = SampleUsageStatus.DRAFT;

    @Column(name = "remark", length = 2000)
    private String remark;
}
