package com.motiveschina.erp.domain.plan.material;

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
    private Long bulkOrderId;

    @Override
    public Specification<MaterialSchedule> toSpec() {
        return Specifications.query(MaterialSchedule.class)
            .and(Objects.nonNull(supplierId), (root, query, builder) -> builder.equal(root.get(MaterialSchedule.Fields.supplier).get("id"), supplierId))
            .and(Objects.nonNull(bulkOrderId), (root, query, builder) -> builder.equal(root.get(MaterialSchedule.Fields.bulkMaterialId), bulkOrderId))
            .getSpec();
    }
}
