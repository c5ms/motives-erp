package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.domain.shipment.bulk.BulkShipment;
import com.motiveschina.erp.domain.core.model.FeeType;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 大货船务运输成本明细
 * <p>
 * 大货出运产生的船务运输成本明细，关联订舱运输成本分摊。
 * </p>
 *
 * <h3>业务定位</h3>
 * <ul>
 *   <li>定位：船务运输成本明细行</li>
 *   <li>中文：大货船务运输成本明细</li>
 *   <li>粒度：出货单 + 费用类型</li>
 * </ul>
 *
 * <h3>职责</h3>
 * <ul>
 *   <li>记录船务运输成本（海运费、报关费、港杂费等）</li>
 *   <li>关联订舱运输成本分摊来源</li>
 *   <li>记录费用承担方</li>
 *   <li>汇率转换为USD金额</li>
 * </ul>
 */
@Table(name = "bulk_cost_shipment")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkShipmentCost extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_cost_id")
    private BulkCost bulkCost;

    @Column(name = "bulk_shipment_id", insertable = false, updatable = false)
    private Long bulkShipmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_shipment_id")
    private BulkShipment bulkShipment;

    @Column(name = "acceptance_id")
    private Long acceptanceId;

    @Column(name = "acceptance_no", length = 50)
    private String acceptanceNo;

    @Column(name = "logistics_fee_id")
    private Long logisticsFeeId;

    @Column(name = "bulk_shipment_order_id")
    private Long bulkShipmentOrderId;

    @Column(name = "shipment_fee_id")
    private Long shipmentFeeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "fee_type", length = 20)
    private FeeType feeType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forwarder_id")
    private Forwarder forwarder;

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
}
