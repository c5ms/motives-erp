package com.motiveschina.erp.domain.common.fabric;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.dictionary.BizDictStatus;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(name = "fabric")
@Getter
@Setter
public class Fabric extends AbstractDomainRoot {

    /**
     *  物料分类
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_category_id")
    private MaterialCategory category;

    /**
     * 物料编码
     */
    @Column(name = "materialName", nullable = false, unique = true)
    private String materialName;

    /**
     * 物料品号 -- 供应商+品号进行唯一性
     */
    @Column(name = "material_item_no", nullable = false, unique = true)
    private String materialItemNo;

    /**
     * 本公司品号(对外不展示实际真实的物料厂家)  唯一 ,考虑系统生成 历史数据 面料编号 JL110005F ，辅料编号 JL176829T格式
     */
    @Column(name = "company_material_item_no")
    private String companyMaterialItemNo;

    /**
     * 采购币种字典 (如 人民币、美元等)
     */
    @Column(name = "purchase_currency_id")
    private String purchaseCurrencyId;

    /**
     * 单位字典 (如 米、个、箱等)
     */
    @Column(name = "unit_id")
    private String unitId;

    /**
     * 开票品名-- 供应商商品开发票时体现发票内容的说明
     */
    @Column(name = "invoice_name")
    private String invoiceName;

    /**
     * 报关品名描述 （给国外加工厂发货或国外卖物料时的时候会使用）
     */
    @Column(name = "customs_description")
    private String customsDescription;

    /**
     * 面料门幅/幅宽 (m) -- 面料
     */
    @Column(name = "fabric_width", precision = 10, scale = 2)
    private BigDecimal fabricWidth;

    /**
     * 密度 -- 面料
     */
    @Column(name = "density", precision = 10, scale = 2)
    private BigDecimal density;

    /**
     * 克重 --面料
     */
    @Column(name = "gram_weight", precision = 10, scale = 2)
    private BigDecimal gramWeight;

    /**
     * 成分 --通用
     */
    @Column(name = "composition")
    private String composition;

    /**
     * 成份-英文  --通用
     */
    @Column(name = "composition_en")
    private String compositionEn;


    /**
     * 颜色 --通用
     */
    @Column(name = "color")
    private String color;

    /**
     * 颜色-英文 --通用
     */
    @Column(name = "color_en")
    private String colorEn;


    /**
     * 规格
     */
    @Column(name = "specification")
    private String specification;

    /**
     * 采购备注
     */
    @Column(name = "purchase_remark")
    private String purchaseRemark;

    /**
     * 采购转换比率
     */
    @Column(name = "purchase_conversion_rate", precision = 20, scale = 6)
    private BigDecimal purchaseConversionRate;

    /**
     * 状态
     */
    @Column(name = "status")
    private BizDictStatus status = BizDictStatus.DRAFT;

    /**
     * 采购单位
     */
    @Column(name = "purchase_unit")
    private String purchaseUnit;

    /**
     * 供应商ID
     */
    @Column(name = "supplier_Id")
    private String supplierId;

    /**
     * 供应商名称
     */
    @Column(name = "supplier_name")
    private String supplierName;

    /**
     * 供方 (国内、国外)
     */
    @Column(name = "supplier_type")
    private String supplierType;


}
