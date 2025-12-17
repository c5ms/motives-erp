package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class MaterialPlanFilter implements DomainFilter<MaterialPlan> {

    private Long customerId;
    private MaterialPlanType type;
    private MaterialPlanStatus status;
    private String styleNo;
    private String materialName;
    private MaterialCategory materialCategory;

    @Override
    public Specification<MaterialPlan> toSpec() {
        return Specifications.query(MaterialPlan.class)
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(MaterialPlan.Fields.customer).get("id"), customerId))
            .and(Objects.nonNull(type), (root, query, builder) -> builder.equal(root.get(MaterialPlan.Fields.type), type))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(MaterialPlan.Fields.status), status))
            .and(StringUtils.isNotBlank(styleNo), (root, query, builder) -> builder.like(root.get(MaterialPlan.Fields.styleNo), "%" + styleNo + "%"))
            .and(StringUtils.isNotBlank(materialName), (root, query, builder) -> builder.like(root.get(MaterialPlan.Fields.material).get("name"), "%" + materialName + "%"))
            .and(Objects.nonNull(materialCategory), (root, query, builder) -> builder.equal(root.get(MaterialPlan.Fields.material).get("category"), materialCategory))
            .getSpec();
    }
}
