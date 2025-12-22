package com.motiveschina.erp.domain.plan.materialv2;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class MaterialScheduleFilter implements DomainFilter<MaterialSchedule> {

    private Long supplierId;
    private Long salesOrderId;
    private Boolean ordered;
    private Long purchaseOrderId;

    @Override
    public Specification<MaterialSchedule> toSpec() {
        return Specifications.query(MaterialSchedule.class)
            .and(Objects.nonNull(supplierId), (root, query, builder) -> builder.equal(root.get(MaterialSchedule.Fields.supplier).get("id"), supplierId))
            .and(Objects.nonNull(salesOrderId), (root, query, builder) -> builder.equal(root.get(MaterialSchedule.Fields.salesOrderId), salesOrderId))
            .and(Objects.nonNull(ordered), (root, query, builder) -> builder.equal(root.get(MaterialSchedule.Fields.ordered), ordered))
            .and(Objects.nonNull(purchaseOrderId), (root, query, builder) -> builder.equal(root.get(MaterialSchedule.Fields.purchaseOrderId), purchaseOrderId))
            .getSpec();
    }
}
