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
@Table(name = "sample_garment_borrow_item")
public class SampleGarmentBorrowItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borrow_id")
    private SampleGarmentBorrow borrow;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_id")
    private Stock stock;

    @Column(name = "borrow_qty")
    private Integer borrowQty;

    @Column(name = "tracking_number")
    private String trackingNumber;

    @Column(name = "returned_qty")
    private Integer returnedQty;

    @Column(name = "lost_qty")
    private Integer lostQty;
}