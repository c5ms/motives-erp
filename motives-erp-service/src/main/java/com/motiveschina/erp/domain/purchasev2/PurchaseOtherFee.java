package com.motiveschina.erp.domain.purchasev2;


import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "purchase_other_fee")
@Getter
@Setter
@FieldNameConstants
public class PurchaseOtherFee extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "物料采购明细状态无效");

    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    /**
     * 采购合同
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_contract_id", nullable = false)
    private PurchaseContract purchaseContract;

    /**
     * 费用类型
     */
    @Column(name = "fee_type", length = 50)
    private String feeType;

    /**
     * 其他费用
     */
    @Column(name = "other_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal otherFee = BigDecimal.ZERO;

    /**
     * 费用说明
     */
    @Column(name = "other_fee_desc", length = 500)
    private String otherFeeDesc;

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PurchaseOtherFeeStatus status = PurchaseOtherFeeStatus.DRAFT;


    public void submit() {
        AssertionUtils.must(this.status == PurchaseOtherFeeStatus.DRAFT, INVALID_STATUS);
        this.status = PurchaseOtherFeeStatus.EFFECTIVE;
    }

    public void revoke() {
        AssertionUtils.must(this.status == PurchaseOtherFeeStatus.EFFECTIVE, INVALID_STATUS);
        if (this.purchaseContract != null && this.purchaseContract.getStatus() == PurchaseContractStatus.EFFECTIVE) {
            throw new IllegalStateException("已提交合同的物料采购单不能撤销");
        }
        this.status = PurchaseOtherFeeStatus.DRAFT;
    }

}
