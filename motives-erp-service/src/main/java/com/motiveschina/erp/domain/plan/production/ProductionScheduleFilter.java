package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class ProductionScheduleFilter implements DomainFilter<ProductionSchedule> {

    private Long factoryId;
    private Long salesOrderId;
    private ProductionScheduleStatus status;
    private Boolean contracted;
    private Long contractId;

    @Override
    public Specification<ProductionSchedule> toSpec() {
        return Specifications.query(ProductionSchedule.class)
            .and(Objects.nonNull(factoryId), (root, query, builder) -> builder.equal(root.get(ProductionSchedule.Fields.factory).get("id"), factoryId))
            .and(Objects.nonNull(salesOrderId), (root, query, builder) -> builder.equal(root.get(ProductionSchedule.Fields.salesOrderId), salesOrderId))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(ProductionSchedule.Fields.status), status))
            .and(Objects.nonNull(contracted), (root, query, builder) -> builder.equal(root.get(ProductionSchedule.Fields.contracted), contracted))
            .and(Objects.nonNull(contractId), (root, query, builder) -> builder.equal(root.get(ProductionSchedule.Fields.contractId), contractId))
            .getSpec();
    }
}
