package com.motiveschina.erp.domain.purchase;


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
@Table(name = "material_purchase_other_fee")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseOtherFee extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "物料采购明细状态无效");

    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    /**
     * 物料采购单
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_order_id", nullable = false)
    private MaterialPurchaseOrder materialPurchaseOrder;

    /**
     * 物料采购合同
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_contract_id", nullable = false)
    private MaterialPurchaseContract materialPurchaseContract;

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
    private MaterialPurchaseOtherFeeStatus status = MaterialPurchaseOtherFeeStatus.DRAFT;


    public void submit() {
        AssertionUtils.must(this.status == MaterialPurchaseOtherFeeStatus.DRAFT, INVALID_STATUS);
        this.status = MaterialPurchaseOtherFeeStatus.EFFECTIVE;
    }

    public void revoke() {
        AssertionUtils.must(this.status == MaterialPurchaseOtherFeeStatus.EFFECTIVE, INVALID_STATUS);
        if (this.materialPurchaseContract != null && this.materialPurchaseContract.getStatus() == MaterialPurchaseContractStatus.EFFECTIVE) {
            throw new IllegalStateException("已提交合同的物料采购单不能撤销");
        }
        this.status = MaterialPurchaseOtherFeeStatus.DRAFT;
    }

}
