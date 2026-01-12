package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.DomainEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "bulk_budget_material")
@Getter
@Setter
public class BulkBudgetMaterial extends AbstractDomainRoot {

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private MaterialCategory category;

    @Column(name = "type", nullable = false)
    private String type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "budget_id", nullable = false)
    private BulkBudget budget;

    @Column(name = "style_no")
    private String styleNo;

    @Column(name = "part")
    private String part;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @Column(name = "specification", length = 200)
    private String specification;

    @Column(name = "composition", length = 100)
    private String composition;

    @Column(name = "width")
    private String width;

    @Column(name = "weight")
    private BigDecimal weight;

    @Column(name = "unit", length = 20)
    private String unit;

    @Column(name = "remark", length = 500)
    private String remark;

    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount;
}

