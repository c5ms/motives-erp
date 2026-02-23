package com.motiveschina.erp.domain.develop.delivery;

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
@Table(name = "sample_order_delivery")
@Getter
@Setter
@FieldNameConstants
public class SampleOrderDelivery extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "sample_order_id", nullable = false)
    private SampleOrder sampleOrder;

    @Column(name = "delivery_date")
    private java.time.LocalDate deliveryDate;

    @Column(name = "express_no", length = 100)
    private String expressNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private SampleOrderDeliveryStatus status = SampleOrderDeliveryStatus.DRAFT;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "remark", length = 2000)
    private String remark;

    public void deliver() {
        this.status = SampleOrderDeliveryStatus.DELIVERED;
    }
}
