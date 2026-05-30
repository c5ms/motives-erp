package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

@Table(name = "material_packing")
@Entity
@Getter
@Setter
@FieldNameConstants
public class MaterialPacking extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_order_id", nullable = false)
    private ShipmentOrder shipmentOrder;

    @Column(name = "shipment_booking_id", insertable = false, updatable = false)
    private Long shipmentBookingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_booking_id")
    private ShipmentBooking shipmentBooking;

    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private GoodType goodType;

    @Column(name = "packing_unit", length = 50)
    private String packingUnit;

    @Column(name = "estimated_qty")
    private Integer estimatedQty;

    @Column(name = "estimated_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal estimatedWeight;

    @Column(name = "estimated_volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal estimatedVolume;

    @Column(name = "actual_qty")
    private Integer actualQty;

    @Column(name = "actual_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal actualWeight;

    @Column(name = "actual_volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal actualVolume;

    @Column(name = "is_stocked", nullable = false)
    private Boolean isStocked = false;

    @Column(name = "responsible_person", length = 50)
    private String responsiblePerson;

    @Column(name = "supplier_id", insertable = false, updatable = false)
    private Long supplierId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "estimated_arrival_date")
    private LocalDate estimatedArrivalDate;

    @Column(name = "is_warehouse_fee_on_site", nullable = false)
    private Boolean isWarehouseFeeOnSite = false;

    @Column(name = "latest_delivery_date")
    private LocalDate latestDeliveryDate;

    @Column(name = "warehouse_no", length = 50)
    private String warehouseNo;

    @PrePersist
    @PreUpdate
    public void tidy() {
        if (this.isStocked == null) {
            this.isStocked = false;
        }
        if (this.isWarehouseFeeOnSite == null) {
            this.isWarehouseFeeOnSite = false;
        }
        if (this.shipmentOrder != null && this.goodType == null) {
            this.goodType = this.shipmentOrder.getGoodType();
        }
    }
}
