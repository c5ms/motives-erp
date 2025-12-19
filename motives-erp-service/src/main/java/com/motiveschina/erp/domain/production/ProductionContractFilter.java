package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class ProductionContractFilter implements DomainFilter<ProductionContract> {

    private Long factoryId;
    private Long planId;
    private ProductionContractStatus status;

    @Override
    public Specification<ProductionContract> toSpec() {
        return Specifications.query(ProductionContract.class)
            .and(Objects.nonNull(factoryId), (root, query, builder) -> builder.equal(root.get(ProductionContract.Fields.factory).get("id"), factoryId))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(ProductionContract.Fields.status), status))
            .and((root, query, builder) -> builder.equal(root.get(ProductionContract.Fields.isDeleted), false))
            .getSpec();
    }
}
