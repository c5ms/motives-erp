package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipment;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;   
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Table(name = "bulk_material_cost_freight")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkMaterialCostFreight extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_cost_id", nullable = false)
    private BulkMaterialCost materialCost;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_shipment_id")
    private MaterialPurchaseShipment materialPurchaseShipment;

    @Column(name = "material_purchase_shipment_id", insertable = false, updatable = false)
    private Long materialPurchaseShipmentId;

    @Column(name = "delivery_booking_fee_id")
    private Long deliveryBookingFeeId;

    @Column(name = "fee_type", length = 30)
    private String feeType;

    @Enumerated(EnumType.STRING)
    @Column(name = "fee_type_cate", length = 20)
    private FeeTypeCate feeTypeCate;

    @Column(name = "currency", length = 10)
    private String currency;

    @Column(name = "allocated_amount_original", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal allocatedAmountOriginal = BigDecimal.ZERO;

    @Column(name = "allocated_amount_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal allocatedAmountUsd = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payer_id")
    private Company payer;

    @Column(name = "payer_id", insertable = false, updatable = false)
    private Long payerId;

    @Column(name = "payer_name", length = 100)
    private String payerName;
}
