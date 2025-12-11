package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.plan.MaterialRequirementQuantity;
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
@Table(name = "material_purchase_item")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseItem extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "物料采购项状态无效");

    /**
     * 物料类别
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", nullable = false, length = 20)
    private MaterialCategory materialCategory;

    /**
     * 需求数量
     */
    @Embedded
    private MaterialRequirementQuantity quantity = MaterialRequirementQuantity.empty();

    /**
     * 合同状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MaterialPurchaseItemStatus status = MaterialPurchaseItemStatus.DRAFT;



    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_order_id")
    private MaterialPurchaseOrder materialPurchaseOrder;

    /**
     * 物料采购明细
     */
    @OneToMany(mappedBy = "materialPurchaseItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseDetail> details = new ArrayList<>();

    @Embedded
    private MaterialPurchaseFee materialPurchaseItemFee = MaterialPurchaseFee.empty();

    public void submit() {
        AssertionUtils.must(this.status == MaterialPurchaseItemStatus.DRAFT, INVALID_STATUS);
        this.status = MaterialPurchaseItemStatus.SUBMITTED;
    }

}
