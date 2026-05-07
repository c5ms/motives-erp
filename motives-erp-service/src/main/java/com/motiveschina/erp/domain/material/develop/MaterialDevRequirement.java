package com.motiveschina.erp.domain.material.develop;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "material_dev_requirement")
@Getter
@Setter
@FieldNameConstants
public class MaterialDevRequirement extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_dev_order_id")
    private MaterialDevOrder materialDevOrder;

    /**
     * 物料名称（必填）
     * 开发人员填写的期望物料名称，提交后自动生成调放样明细
     */
    @Column(name = "material_name", length = 200, nullable = false)
    private String materialName;

    @Column(name = "garment_style", length = 200)
    private String garmentStyle;

    @Column(name = "use_part", length = 200)
    private String usePart;

    @Column(name = "factory_country_region", length = 200)
    private String factoryCountryRegion;

    @Column(name = "quality_requirement", length = 1000)
    private String qualityRequirement;

    @Column(name = "price_requirement", length = 500)
    private String priceRequirement;

    @Column(name = "color_requirement", length = 500)
    private String colorRequirement;

    @Column(name = "quantity_requirement", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantityRequirement;

    @Column(name = "unit", length = 50)
    private String unit;

    @Column(name = "delivery_requirement", length = 500)
    private String deliveryRequirement;

    @Column(name = "inspection_requirement", length = 1000)
    private String inspectionRequirement;

    @Column(name = "garment_post_process", length = 500)
    private String garmentPostProcess;

    @Column(name = "other_requirement", length = 1000)
    private String otherRequirement;
}
