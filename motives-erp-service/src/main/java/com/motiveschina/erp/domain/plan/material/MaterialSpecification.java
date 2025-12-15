package com.motiveschina.erp.domain.plan.material;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Embeddable
@Getter
@Setter(AccessLevel.PROTECTED)
@EqualsAndHashCode
public class MaterialSpecification {

    @Column(name = "material_specification", length = 200)
    private String specification;

    @Column(name = "material_composition", length = 100)
    private String composition;

    @Column(name = "material_width", length = 50)
    private String width;

    @Column(name = "material_gram_weight", precision = 18, scale = 8)
    private BigDecimal gramWeight;


    public static MaterialSpecification of(String specification, String composition, String width, BigDecimal gramWeight) {
        var spec = new MaterialSpecification();
        spec.specification = specification;
        spec.composition = composition;
        spec.width = width;
        spec.gramWeight = gramWeight;
        return spec;
    }

}
