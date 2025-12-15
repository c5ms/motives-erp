package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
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

    @Column(name = "material_plan_id", nullable = false, length = 20)
    private String materialPlanId;

    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    /**
     * 物料类别
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", nullable = false, length = 20)
    private MaterialCategory materialCategory;

    /**
     * 采购需求数量
     */
    @Column(name = "demand_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal demandQty = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_order_id")
    private MaterialPurchaseOrder materialPurchaseOrder;

    /**
     * 物料采购明细
     */
    @OneToMany(mappedBy = "materialPurchaseItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseDetail> details = new ArrayList<>();

    /**
     * 采购费用
     */
    @Embedded
    private MaterialPurchaseFee materialPurchaseItemFee = MaterialPurchaseFee.empty();

}
