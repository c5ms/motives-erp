package com.motiveschina.erp.domain.plan.materialv2;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class MaterialPlanFilter implements DomainFilter<MaterialPlanV2> {

    private Long customerId;
    private String styleNo;
    private String materialName;
    private Long salesOrderId;
    private Long salesOrderMaterialId;
    private Boolean purchaseCompleted;

    @Override
    public Specification<MaterialPlanV2> toSpec() {
        return Specifications.query(MaterialPlanV2.class)
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(MaterialPlanV2.Fields.customer).get("id"), customerId))
            .and(StringUtils.isNotBlank(styleNo), (root, query, builder) -> builder.like(root.get(MaterialPlanV2.Fields.styleNo), "%" + styleNo + "%"))
            .and(StringUtils.isNotBlank(materialName), (root, query, builder) -> builder.like(root.get(MaterialPlanV2.Fields.material).get("name"), "%" + materialName + "%"))
            .and(Objects.nonNull(salesOrderId), (root, query, builder) -> builder.equal(root.get(MaterialPlanV2.Fields.salesOrderId), salesOrderId))
            .and(Objects.nonNull(salesOrderMaterialId), (root, query, builder) -> builder.equal(root.get(MaterialPlanV2.Fields.salesOrderMaterialId), salesOrderMaterialId))
            .and(Objects.nonNull(purchaseCompleted), (root, query, builder) -> builder.equal(root.get(MaterialPlanV2.Fields.purchaseCompleted), purchaseCompleted))
            .getSpec();
    }
}
