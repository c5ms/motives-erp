package com.motiveschina.erp.domain.sys.material;

import com.motiveschina.erp.domain.shared.model.MaterialCategory;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Entity
@Table(name = "sys_material_type")
@Getter
@Setter
@FieldNameConstants
public class MaterialType extends AbstractDomainRoot {

    @Column(name = "path", length = 500)
    public String path;
    @Column(name = "parent_id")
    private Long parentId;
    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20)
    private MaterialCategory category;
    @Column(name = "name", length = 200)
    private String name;
    @Enumerated(EnumType.STRING)
    @Column(name = "nature", length = 20)
    private MaterialNature nature;
    @Column(name = "description", length = 500)
    private String description;
    @Column(name = "code", length = 500)
    private String code;
}
