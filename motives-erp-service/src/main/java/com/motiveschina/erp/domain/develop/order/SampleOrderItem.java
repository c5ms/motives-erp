package com.motiveschina.erp.domain.develop.order;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import static jakarta.persistence.FetchType.LAZY;

@Entity
@Table(name = "sample_order_item")
@Getter
@Setter
@FieldNameConstants
public class SampleOrderItem extends AbstractDomainRoot {

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "sample_order_id")
    private SampleOrder sampleOrder;

    @Column(name = "color", length = 100)
    private String color;

    @Column(name = "size", length = 50)
    private String size;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "description", length = 500)
    private String description;
}
