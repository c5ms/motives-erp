package com.motiveschina.erp.domain.common.material;


import com.motiveschina.erp.domain.dictionary.BizDictStatus;
import com.motiveschina.erp.domain.shared.enums.CategoryType;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "material_category")
@Getter
@Setter
public class MaterialCategory extends AbstractDomainRoot {

    /**
     * 类型 面料、辅料
     */
    @Column(name = "category", nullable = false)
    private CategoryType category;

    /**
     * 子分类 id
     */
    @Column(name = "subcategory_id", nullable = false)
    private Long subcategoryId;
    /**
     * 子分类 名称
     */
    @Column(name = "subcategory", nullable = false)
    private String subcategory;

    /**
     * 物料名称
     */
    @Column(name = "name")
    private String name;

    /**
     * 单位
     */
    @Column (name = "unit")
    private String unit;

    /**
     * 备注
     */
    @Column (name = "remark")
    private String remark;

    /**
     * 状态
     */
    @Column(name = "status")
    private BizDictStatus status = BizDictStatus.DRAFT;

}
