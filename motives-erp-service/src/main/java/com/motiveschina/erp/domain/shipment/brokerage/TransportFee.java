package com.motiveschina.erp.domain.shipment.commission;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.FeeType;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * 运输费用
 * 定位：领域层子实体
 */
@Table(name = "transport_fee")
@Entity
@Getter
@Setter
@FieldNameConstants
public class TransportFee extends AbstractDomainRoot {

    // 所属委托单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transport_order_id", nullable = false)
    private TransportOrder transportOrder;

    // 所属委托单ID
    @Column(name = "transport_order_id", insertable = false, updatable = false)
    private Long transportOrderId;

    // 往来账户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    // 往来账户ID
    @Column(name = "company_id", insertable = false, updatable = false)
    private Long companyId;

    // 费用类型
    @Enumerated(EnumType.STRING)
    @Column(name = "fee_type", length = 30)
    private FeeType feeType;

    // 币种
    @Column(name = "currency", length = 10)
    private String currency;

    // 预估金额
    @Column(name = "expected_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal expectedAmount;

    // 实际金额
    @Column(name = "actual_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal actualAmount;

    // 备注
    @Column(name = "remark", length = 500)
    private String remark;
}
