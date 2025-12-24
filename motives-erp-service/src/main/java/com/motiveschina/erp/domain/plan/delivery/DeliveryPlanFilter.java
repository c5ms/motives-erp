package com.motiveschina.erp.domain.plan.delivery;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class DeliveryPlanFilter implements DomainFilter<DeliveryPlan> {

    private Long customerId;
    private String styleNo;
    private Long salesOrderId;
    private Boolean scheduleCompleted;
    private Boolean deliveryCompleted;

    @Override
    public Specification<DeliveryPlan> toSpec() {
        return Specifications.query(DeliveryPlan.class)
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(DeliveryPlan.Fields.customer).get("id"), customerId))
            .and(StringUtils.isNotBlank(styleNo), (root, query, builder) -> builder.like(root.get(DeliveryPlan.Fields.styleNo), "%" + styleNo + "%"))
            .and(Objects.nonNull(salesOrderId), (root, query, builder) -> builder.equal(root.get(DeliveryPlan.Fields.salesOrderId), salesOrderId))
            .and(Objects.nonNull(scheduleCompleted), (root, query, builder) -> builder.equal(root.get(DeliveryPlan.Fields.scheduleCompleted), scheduleCompleted))
            .and(Objects.nonNull(deliveryCompleted), (root, query, builder) -> builder.equal(root.get(DeliveryPlan.Fields.deliveryCompleted), deliveryCompleted))
            .getSpec();
    }
}

