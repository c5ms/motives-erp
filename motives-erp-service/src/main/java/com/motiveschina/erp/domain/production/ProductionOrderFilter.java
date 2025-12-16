package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class ProductionOrderFilter implements DomainFilter<ProductionOrder> {

    private Long factoryId;
    private ProductionOrderStatus status;
    private ProductionOrderType type;
    private ProductionMode productionMode;

    @Override
    public Specification<ProductionOrder> toSpec() {
        return Specifications.query(ProductionOrder.class)
            .and(Objects.nonNull(factoryId), (root, query, builder) -> builder.equal(root.get(ProductionOrder.Fields.factory).get("id"), factoryId))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(ProductionOrder.Fields.status), status))
            .and(Objects.nonNull(type), (root, query, builder) -> builder.equal(root.get(ProductionOrder.Fields.type), type))
            .and(Objects.nonNull(productionMode), (root, query, builder) -> builder.equal(root.get(ProductionOrder.Fields.productionMode), productionMode))
            .getSpec();
    }
}
