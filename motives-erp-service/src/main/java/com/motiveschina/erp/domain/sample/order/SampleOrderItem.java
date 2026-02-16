package com.motiveschina.erp.domain.sample.order;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "sample_order_item")
@Getter
@Setter
@FieldNameConstants
public class SampleOrderItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_order_id")
    private SampleOrder sampleOrder;

    @Column(name = "color", length = 100)
    private String color;

    @Column(name = "size", length = 50)
    private String size;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Column(name = "name", length = 50)
    private String name;

    @Column(name = "remark", length = 500)
    private String remark;

    @Column(name = "is_charge")
    private Boolean isCharge = true;

    @Column(name = "charge_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal chargeUnitPrice = BigDecimal.ZERO;
}
