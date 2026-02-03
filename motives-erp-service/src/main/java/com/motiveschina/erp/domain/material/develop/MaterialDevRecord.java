package com.motiveschina.erp.domain.material.develop;

import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Entity
@Table(name = "material_dev_record")
@Getter
@Setter
@FieldNameConstants
public class MaterialDevRecord extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_dev_order_id")
    private MaterialDevOrder materialDevOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "dev_category", length = 100)
    private String devCategory;

    @Column(name = "situation_remark", length = 1000)
    private String situationRemark;
}
