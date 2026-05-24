package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.FeeType;
import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlement;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Table(name = "shipment_fee")
@Entity
@Getter
@Setter
@FieldNameConstants
public class ShipmentFee extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_order_id", nullable = false)
    private ShipmentOrder shipmentOrder;

    @Column(name = "shipment_order_id", insertable = false, updatable = false)
    private Long shipmentOrderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "company_id", insertable = false, updatable = false)
    private Long companyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forwarder_id")
    private Forwarder forwarder;

    @Column(name = "forwarder_id", insertable = false, updatable = false)
    private Long forwarderId;

    @Enumerated(EnumType.STRING)
    @Column(name = "fee_type", length = 20)
    private FeeType feeType;

    @Column(name = "currency", length = 10)
    private String currency;

    @Column(name = "expected_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal expectedAmount;

    @Column(name = "actual_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal actualAmount;

    @Column(name = "remark", length = 500)
    private String remark;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logistics_settlement_id")
    private LogisticsSettlement settlement;

    @Column(name = "is_settled", columnDefinition = "boolean default false")
    private Boolean isSettled = false;

    @PrePersist
    @PreUpdate
    public void tidy() {
        if (Boolean.TRUE.equals(this.isSettled)) {
            AssertionUtils.must(this.settlement != null, "已结算的费用必须关联结算单");
        }
    }
}
