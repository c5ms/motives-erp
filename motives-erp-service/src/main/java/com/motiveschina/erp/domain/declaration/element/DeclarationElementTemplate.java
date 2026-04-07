package com.motiveschina.erp.domain.declaration.element;

import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Entity
@Table(name = "declaration_element_template",
        indexes = {
            @Index(name = "idx_decl_template_style", columnList = "style_id"),
            @Index(name = "idx_decl_template_material", columnList = "material_id"),
            @Index(name = "idx_decl_template_type_created", columnList = "type, create_at")
        })
@Getter
@Setter
@FieldNameConstants
public class DeclarationElementTemplate extends AbstractDomainRoot {

    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 20, nullable = false)
    private DeclarationElementType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @Column(name = "hs_code", length = 20)
    private String hsCode;

    @Column(name = "declaration_name", length = 500)
    private String declarationName;

    @Column(name = "stuff", length = 255)
    private String stuff;

    @Column(name = "goods_spec", length = 255)
    private String goodsSpec;

    @Column(name = "goods_model", length = 255)
    private String goodsModel;

    @Column(name = "goods_brand", length = 255)
    private String goodsBrand;

    @Column(name = "unit", length = 20)
    private String unit;

    @Column(name = "domestic_source", length = 200)
    private String domesticSource;

    @Column(name = "remark", length = 500)
    private String remark;
}
