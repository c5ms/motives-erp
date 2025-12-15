package com.motiveschina.erp.domain.plan.delivery;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class DeliveryPlanFilter implements DomainFilter<DeliveryPlan> {

    private Long orderId;
    private Long customerId;
    private DeliveryPlanType type;
    private DeliveryPlanStatus status;

    @Override
    public Specification<DeliveryPlan> toSpec() {
        return Specifications.query(DeliveryPlan.class)
            .and(Objects.nonNull(orderId), (root, query, builder) -> builder.equal(root.get(DeliveryPlan.Fields.orderId), orderId))
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(DeliveryPlan.Fields.customer).get("id"), customerId))
            .and(Objects.nonNull(type), (root, query, builder) -> builder.equal(root.get(DeliveryPlan.Fields.type), type))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(DeliveryPlan.Fields.status), status))
            .getSpec();
    }
}
