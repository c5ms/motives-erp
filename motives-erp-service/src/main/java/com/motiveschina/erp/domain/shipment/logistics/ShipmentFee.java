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

/**
 * 出运费用
 * 定位：领域层子实体
 */
@Table(name = "shipment_fee")
@Entity
@Getter
@Setter
@FieldNameConstants
public class ShipmentFee extends AbstractDomainRoot {

    // 用户关联 所属出运订舱单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private ShipmentBooking booking;

    // 映射字段 所属出运订舱单ID
    @Column(name = "booking_id", insertable = false, updatable = false)
    private Long bookingId;

    // 兼容过渡期：所属出运单（已迁移到 booking）
    @Deprecated
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_order_id")
    private ShipmentOrder shipmentOrder;

    // 兼容过渡期：所属出运单ID
    @Deprecated
    @Column(name = "shipment_order_id", insertable = false, updatable = false)
    private Long shipmentOrderId;

    // 用户输入 公司
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    // 映射字段 公司ID
    @Column(name = "company_id", insertable = false, updatable = false)
    private Long companyId;

    // 用户输入 货代
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forwarder_id")
    private Forwarder forwarder;

    // 映射字段 货代ID
    @Column(name = "forwarder_id", insertable = false, updatable = false)
    private Long forwarderId;

    // 用户输入 费用类型
    @Enumerated(EnumType.STRING)
    @Column(name = "fee_type", length = 20)
    private FeeType feeType;

    // 用户输入 币种
    @Column(name = "currency", length = 10)
    private String currency;

    // 用户输入 预估金额
    @Column(name = "expected_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal expectedAmount;

    // 用户输入 实际金额
    @Column(name = "actual_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal actualAmount;

    // 用户输入 备注
    @Column(name = "remark", length = 500)
    private String remark;

    // 系统关联 物流结算单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logistics_settlement_id")
    private LogisticsSettlement settlement;

    // 状态机控制 是否已结算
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