package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class ProductionMaterialReturnFilter implements DomainFilter<ProductionMaterialReturn> {

    private Long productionScheduleId;
    private Long factoryId;
    private Long customerId;
    private ProductionMaterialReturnStatus status;

    @Override
    public Specification<ProductionMaterialReturn> toSpec() {
        return Specifications.query(ProductionMaterialReturn.class)
            .and(Objects.nonNull(productionScheduleId), (root, query, builder) -> builder.equal(root.get(ProductionMaterialReturn.Fields.productionScheduleId), productionScheduleId))
            .and(Objects.nonNull(factoryId), (root, query, builder) -> builder.equal(root.get(ProductionMaterialReturn.Fields.factory).get("id"), factoryId))
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(ProductionMaterialReturn.Fields.customer).get("id"), customerId))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(ProductionMaterialReturn.Fields.status), status))
            .getSpec();
    }
}
