package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.FeeType;
import com.motiveschina.erp.domain.shipment.exp.MaterialShipment;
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
 * 物料出运运输成本分摊
 * <p>
 * 物料出运产生的船务运输成本分摊到物料成本明细。
 * </p>
 *
 * <h3>业务定位</h3>
 * <ul>
 *   <li>定位：物料出运运输成本分摊明细</li>
 *   <li>中文：物料出运运输成本分摊</li>
 *   <li>粒度：物料成本明细 + 费用类型</li>
 * </ul>
 *
 * <h3>职责</h3>
 * <ul>
 *   <li>记录物料出运运输成本分摊金额</li>
 *   <li>关联物料出运运输成本来源</li>
 *   <li>记录费用承担方</li>
 *   <li>汇率转换为USD金额</li>
 * </ul>
 */
@Table(name = "bulk_cost_freight")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkFreightCost extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_cost_id", nullable = false)
    private BulkMaterialCost materialCost;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_export_id")
    private MaterialShipment materialShipment;

    @Column(name = "material_export_id", insertable = false, updatable = false)
    private Long materialShipmentId;

    @Column(name = "logistics_fee_id")
    private Long logisticsFeeId;

    @Column(name = "shipment_fee_id")
    private Long shipmentFeeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "fee_type", length = 20)
    private FeeType feeType;

    @Column(name = "currency", length = 10)
    private String currency;

    @Column(name = "allocated_amount_original", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal allocatedAmountOriginal = BigDecimal.ZERO;

    @Column(name = "allocated_amount_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal allocatedAmountUsd = BigDecimal.ZERO;

    @Column(name = "rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal rate;

    @Column(name = "ship_date")
    private LocalDate shipDate;

    @Column(name = "ship_quantity")
    private Integer shipQuantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payer_id")
    private Company payer;

    @Column(name = "payer_id", insertable = false, updatable = false)
    private Long payerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forwarder_id")
    private Forwarder forwarder;
}
