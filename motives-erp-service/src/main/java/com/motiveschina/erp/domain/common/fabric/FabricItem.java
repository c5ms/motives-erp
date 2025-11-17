package com.motiveschina.erp.domain.common.fabric;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "common_fabric")
@Getter
@Setter
public class FabricItem {


    /**
     * 分类
     */
    private Long FabricFabricClassifyId;

    /**
     * 物料编码
     */
    @Column(name = "material_code", nullable = false, unique = true)
    private String materialCode;

    /**
     * 物料品号
     */
    @Column(name = "material_item_no")
    private String materialItemNo;

    /**
     * 景泰蓝品号
     */
    @Column(name = "jingtai_blue_item_no")
    private String jingtaiBlueItemNo;

    /**
     * 英文名称
     */
    @Column(name = "name_en")
    private String nameEn;

    /**
     * 物料类型
     */
    @Column(name = "material_type")
    private String materialType;

    /**
     * 物料大类
     */
    @Column(name = "material_category")
    private String materialCategory;

    /**
     * 物料小类
     */
    @Column(name = "material_sub_category")
    private String materialSubCategory;

    /**
     * 采购币种
     */
    @Column(name = "purchase_currency")
    private String purchaseCurrency;

    /**
     * 单位
     */
    @Column(name = "unit")
    private String unit;

    /**
     * 开票品名
     */
    @Column(name = "invoice_name")
    private String invoiceName;

    /**
     * 报关品名描述
     */
    @Column(name = "customs_description")
    private String customsDescription;

    /**
     * 密度
     */
    @Column(name = "density", precision = 10, scale = 2)
    private BigDecimal density;

    /**
     * 克重
     */
    @Column(name = "gram_weight", precision = 10, scale = 2)
    private BigDecimal gramWeight;

    /**
     * 成份
     */
    @Column(name = "composition")
    private String composition;

    /**
     * 成分中文
     */
    @Column(name = "composition_cn")
    private String compositionCn;

    /**
     * 采购备注
     */
    @Column(name = "purchase_remark")
    private String purchaseRemark;

    /**
     * 颜色英
     */
    @Column(name = "color_en")
    private String colorEn;

    /**
     * 颜色
     */
    @Column(name = "color_cn")
    private String colorCn;

    /**
     * 规格
     */
    @Column(name = "specification")
    private String specification;

    /**
     * 采购价
     */
    @Column(name = "purchase_price", precision = 20, scale = 4)
    private BigDecimal purchasePrice;

    /**
     * 采购转换比率
     */
    @Column(name = "purchase_conversion_rate", precision = 20, scale = 6)
    private BigDecimal purchaseConversionRate;

    /**
     * 是否停用
     */
    @Column(name = "is_disabled")
    private Boolean disabled;

    /**
     * 供方
     */
    @ManyToOne
    @JoinColumn(name = "supplier_id")
    private String supplier;

    /**
     * 常采供应商
     */
    @ManyToOne
    @JoinColumn(name = "preferred_supplier_id")
    private String preferredSupplier;

    /**
     * 原始类别
     */
    @Column(name = "original_category")
    private String originalCategory;

    /**
     * 采购单位
     */
    @Column(name = "purchase_unit")
    private String purchaseUnit;

    /**
     * 面料门幅 (m)
     */
    @Column(name = "fabric_width", precision = 10, scale = 2)
    private BigDecimal fabricWidth;

    /**
     * 计量单位
     */
    @Column(name = "measure_unit")
    private String measureUnit;

    /**
     * 供应商
     */
    @Column(name = "supplier_name")
    private String supplierName;

    /**
     * 币种
     */
    @Column(name = "currency")
    private String currency;

    /**
     * 是否禁用
     */
    @Column(name = "is_blocked")
    private Boolean blocked;


}
