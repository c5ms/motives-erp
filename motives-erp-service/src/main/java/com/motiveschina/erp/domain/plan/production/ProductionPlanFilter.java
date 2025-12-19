package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class ProductionPlanFilter implements DomainFilter<ProductionPlan> {

    private Long salesOrderId;
    private Long customerId;
    private String styleNo;
    private Boolean scheduleCompleted;
    private Boolean productionCompleted;

    @Override
    public Specification<ProductionPlan> toSpec() {
        return Specifications.query(ProductionPlan.class)
            .and(Objects.nonNull(salesOrderId), (root, query, builder) -> builder.equal(root.get(ProductionPlan.Fields.salesOrderId), salesOrderId))
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(ProductionPlan.Fields.customer).get("id"), customerId))
            .and(StringUtils.isNotBlank(styleNo), (root, query, builder) -> builder.like(root.get(ProductionPlan.Fields.styleNo), "%" + styleNo + "%"))
            .and(Objects.nonNull(scheduleCompleted), (root, query, builder) -> builder.equal(root.get(ProductionPlan.Fields.scheduleCompleted), scheduleCompleted))
            .and(Objects.nonNull(productionCompleted), (root, query, builder) -> builder.equal(root.get(ProductionPlan.Fields.productionCompleted), productionCompleted))
            .getSpec();
    }
}
