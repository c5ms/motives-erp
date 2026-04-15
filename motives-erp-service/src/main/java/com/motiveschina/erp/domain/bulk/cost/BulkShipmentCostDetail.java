package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

@Table(name = "bulk_shipment_cost_detail")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkShipmentCostDetail extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_cost_id")
    private BulkShipmentCost shipmentCost;

    @Column(name = "bulk_shipment_id", insertable = false, updatable = false)
    private Long bulkShipmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_shipment_id")
    private BulkShipment bulkShipment;

    @Column(name = "booking_id")
    private Long bookingId;

    @Column(name = "booking_no", length = 50)
    private String bookingNo;

    @Column(name = "delivery_booking_fee_id")
    private Long deliveryBookingFeeId;

    @Column(name = "fee_type", length = 50)
    private String feeType;

    @Column(name = "fee_type_cate", length = 20)
    private String feeTypeCate;

    @Column(name = "forwarder_name", length = 100)
    private String forwarderName;

    @Column(name = "invoice_no", length = 50)
    private String invoiceNo;

    @Column(name = "ship_date")
    private LocalDate shipDate;

    @Column(name = "ship_quantity")
    private Integer shipQuantity;

    @Column(name = "currency", length = 10)
    private String currency;

    @Column(name = "shipping_cost_original", precision = 19, scale = 4)
    private BigDecimal shippingCostOriginal;

    @Column(name = "rate", precision = 19, scale = 6)
    private BigDecimal rate;

    @Column(name = "shipping_cost_usd", precision = 19, scale = 4)
    private BigDecimal shippingCostUsd;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payer_id")
    private Company payer;

    @Column(name = "payer_id", insertable = false, updatable = false)
    private Long payerId;

    @Column(name = "payer_name", length = 100)
    private String payerName;
}