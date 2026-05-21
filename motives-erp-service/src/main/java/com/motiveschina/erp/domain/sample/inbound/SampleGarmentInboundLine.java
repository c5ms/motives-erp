package com.motiveschina.erp.domain.sample.inbound;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Getter
@Setter
@FieldNameConstants
@Entity
@Table(name = "sample_garment_inbound_line")
public class SampleGarmentInboundLine extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private SampleGarmentInboundOrder order;

    @Column(name = "color")
    private String color;

    @Column(name = "size")
    private String size;

    @Column(name = "composition")
    private String composition;

    @Column(name = "qty")
    private Integer qty;

    @Column(name = "unit_price", precision = 18, scale = 2)
    private BigDecimal unitPrice;
}