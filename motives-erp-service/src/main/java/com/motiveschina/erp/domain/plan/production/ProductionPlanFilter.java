package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class ProductionPlanFilter implements DomainFilter<ProductionPlan> {

    private Long orderId;
    private Long customerId;
    private ProductionPlanType type;
    private ProductionScheduleStatus scheduleStatus;
    private ProductionPlanStatus productionStatus;

    @Override
    public Specification<ProductionPlan> toSpec() {
        return Specifications.query(ProductionPlan.class)
            .and(Objects.nonNull(orderId), (root, query, builder) -> builder.equal(root.get(ProductionPlan.Fields.salesOrderId), orderId))
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(ProductionPlan.Fields.customer).get("id"), customerId))
            .and(Objects.nonNull(type), (root, query, builder) -> builder.equal(root.get(ProductionPlan.Fields.type), type))
            .and(Objects.nonNull(scheduleStatus), (root, query, builder) -> builder.equal(root.get(ProductionPlan.Fields.scheduleStatus), scheduleStatus))
            .and(Objects.nonNull(productionStatus), (root, query, builder) -> builder.equal(root.get(ProductionPlan.Fields.productionStatus), productionStatus))
            .getSpec();
    }
}
