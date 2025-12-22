package com.motiveschina.erp.domain.purchase;

import java.math.BigDecimal;

import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 送货通知单项目
 *
 * 送货通知单的明细项，具体送什么物料，送多少
 *
 */
@Entity
@Table(name = "material_delivery_notes_item")
@Getter
@Setter
@FieldNameConstants
public class MaterialDeliveryNotesItem extends AbstractDomainRoot {

    /**
     * 送货通知单
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_delivery_notes_id", nullable = false)
    private MaterialDeliveryNotes materialDeliveryNotes;

    /**
     * 采购项目
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_item_id", nullable = false)
    private MaterialPurchaseItem materialPurchaseItem;

    /**
     * 供应商物料
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_material_id")
    private SupplierMaterial supplierMaterial;

    /**
     * 品名
     */
    @Column(name = "supplier_product_no", length = 100)
    private String supplierProductNo;

    /**
     * 颜色
     */
    @Column(name = "color", length = 50)
    private String color;

    /**
     * 规格
     */
    @Column(name = "specification", length = 100)
    private String specification;

    /**
     * 成份
     */
    @Column(name = "composition", length = 100)
    private String composition;

    /**
     * 基本数量
     */
    @Column(name = "base_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal baseQty = BigDecimal.ZERO;

    /**
     * 发货数量
     */
    @Column(name = "qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal qty = BigDecimal.ZERO;

    /**
     * 转换比率
     */
    @Column(name = "conversion_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal conversionRate = BigDecimal.ONE;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

}