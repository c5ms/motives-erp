package com.motiveschina.erp.domain.plan.delivery;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class DeliveryScheduleFilter implements DomainFilter<DeliverySchedule> {

    private Long carrierId;
    private Long salesOrderId;
    private Boolean contracted;

    @Override
    public Specification<DeliverySchedule> toSpec() {
        return Specifications.query(DeliverySchedule.class)
            .and(Objects.nonNull(carrierId), (root, query, builder) -> builder.equal(root.get(DeliverySchedule.Fields.carrier).get("id"), carrierId))
            .and(Objects.nonNull(salesOrderId), (root, query, builder) -> builder.equal(root.get(DeliverySchedule.Fields.salesOrderId), salesOrderId))
            .and(Objects.nonNull(contracted), (root, query, builder) -> builder.equal(root.get(DeliverySchedule.Fields.contracted), contracted))
            .getSpec();
    }
}

