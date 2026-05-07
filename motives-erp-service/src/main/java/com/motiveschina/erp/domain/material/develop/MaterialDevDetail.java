package com.motiveschina.erp.domain.material.develop;

import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 采购开发明细
 * 用于采购人员手动填写开发过程中的采购信息
 */
@Entity
@Table(name = "material_dev_detail")
@Getter
@Setter
@FieldNameConstants
public class MaterialDevDetail extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_dev_order_id")
    private MaterialDevOrder materialDevOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    // 规则：供应商信息独立保存，采购人员选择供应商档案
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "dev_category", length = 50)
    private String devCategory;

    @Column(name = "situation_description", length = 500)
    private String situationDescription;

    // 废弃字段：保留历史数据兼容
    @Column(name = "material_code", length = 100)
    private String materialCode;

    @Column(name = "supplier_name", length = 100)
    private String supplierName;
}