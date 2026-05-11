package com.motiveschina.erp.domain.inventory.sample;

import com.motiveschina.erp.domain.inventory.stock.Stock;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Getter
@Setter
@FieldNameConstants
@Entity
@Table(name = "sample_garment_outbound_item")
public class SampleGarmentOutboundItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "outbound_id")
    private SampleGarmentOutbound outbound;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_id")
    private Stock stock;

    @Column(name = "qty")
    private Integer qty;
}