package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.domain.financial.otherfee.OtherFee;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * 其他费用关联
 * <p>
 * 其他费用单与成本单的关联关系。
 * </p>
 *
 * <h3>业务定位</h3>
 * <ul>
 *   <li>定位：其他费用关联</li>
 *   <li>中文：其他费用关联</li>
 *   <li>粒度：其他费用单</li>
 * </ul>
 *
 * <h3>职责</h3>
 * <ul>
 *   <li>关联其他费用单到成本单</li>
 *   <li>记录其他费用金额(USD)</li>
 * </ul>
 */
@Entity
@Table(name = "bulk_shipment_cost_other_fee")
@Getter
@Setter
@FieldNameConstants
public class BulkShipmentCostOtherFee extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cost_id", nullable = false)
    private BulkShipmentCost cost;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "other_fee_id", nullable = false)
    private OtherFee otherFee;

    @Column(name = "amount_usd", precision = 18, scale = 8)
    private BigDecimal amountUsd;
}
