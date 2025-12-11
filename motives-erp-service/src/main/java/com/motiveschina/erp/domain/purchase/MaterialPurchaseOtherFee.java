package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.plan.MaterialRequirement;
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
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "material_purchase_other_fee")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseOtherFee extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "物料采购其他费用状态无效");

    /**
     * 费用类别
     */
    @Column(name = "category", nullable = false, length = 50)
    private String category;

    /**
     * 采购数量
     */
    @Column(name = "quantity", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MaterialPurchaseOtherFeeStatus status = MaterialPurchaseOtherFeeStatus.DRAFT;



    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_order_id")
    private MaterialPurchaseOrder materialPurchaseOrder;

    /**
     * 物料需求集合
     */
    @OneToMany(mappedBy = "materialPurchaseOtherFee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialRequirement> materialRequirements = new ArrayList<>();

    public void submit() {
        AssertionUtils.must(this.status == MaterialPurchaseOtherFeeStatus.DRAFT, INVALID_STATUS);
        this.status = MaterialPurchaseOtherFeeStatus.SUBMITTED;
    }

}
