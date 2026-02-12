package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.domain.shared.model.IsCompleted;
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
    private Long bulkOrderId;
    private IsCompleted contractStatus;
    private Long contractId;

    @Override
    public Specification<ProductionSchedule> toSpec() {
        return Specifications.query(ProductionSchedule.class)
            .and(Objects.nonNull(factoryId), (root, query, builder) -> builder.equal(root.get(ProductionSchedule.Fields.factory).get("id"), factoryId))
            .and(Objects.nonNull(bulkOrderId), (root, query, builder) -> builder.equal(root.get(ProductionSchedule.Fields.bulkOrderId), bulkOrderId))
            .and(Objects.nonNull(contractStatus), (root, query, builder) -> builder.equal(root.get(ProductionSchedule.Fields.contractStatus), contractStatus))
            .and(Objects.nonNull(contractId), (root, query, builder) -> builder.equal(root.get(ProductionSchedule.Fields.contractId), contractId))
            .getSpec();
    }
}
