package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.util.Collection;
import java.util.Objects;

@Getter
@Builder
public final class FactoryMaterialRemainderFilter implements DomainFilter<FactoryMaterialRemainder> {

    private Long factoryId;
    private Collection<Long> bulkOrderIds;
    private FactoryMaterialRemainderStatus status;

    @Override
    public Specification<FactoryMaterialRemainder> toSpec() {
        return Specifications.query(FactoryMaterialRemainder.class)
            .and(Objects.nonNull(factoryId), (root, query, builder) -> builder.equal(root.get(FactoryMaterialRemainder.Fields.factory).get("id"), factoryId))
            .and(Objects.nonNull(bulkOrderIds) && !bulkOrderIds.isEmpty(), (root, query, builder) -> root.get(FactoryMaterialRemainder.Fields.bulkOrderId).in(bulkOrderIds))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(FactoryMaterialRemainder.Fields.status), status))
            .getSpec();
    }
}
