package com.motiveschina.erp.domain.purchase;


import com.motiveschina.erp.domain.plan.MaterialRequirement;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "material_purchase_detail")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseDetail extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "物料采购明细状态无效");

    /**
     * 物料需求
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_requirement_id")
    private MaterialRequirement materialRequirement;

    /**
     * 采购单价
     */
    @Column(name = "price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal price = BigDecimal.ZERO;

    /**
     * 采购单位
     */
    @Column(name = "unit", length = 50)
    private String unit;

    /**
     * 基本单位
     */
    @Column(name = "base_unit", length = 50)
    private String baseUnit;

    /**
     * 转换比率
     */
    @Column(name = "conversion_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal conversionRate = BigDecimal.ZERO;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_item_id")
    private MaterialPurchaseItem materialPurchaseItem;


}
