package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "material_purchase_fee")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseFee extends AbstractDomainRoot {

    // 大货订单 ID
    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    // 关联采购项
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_id")
    private MaterialPurchaseSchedule purchaseSchedule;

    // 费用类型
    @Column(name = "fee_type", length = 50)
    private String feeType;

    // 费用金额
    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount = BigDecimal.ZERO;

    // 备注
    @Column(name = "remark", length = 500)
    private String remark;

}
