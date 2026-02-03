package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public class FactoryMaterialRemainFilter implements DomainFilter<FactoryMaterialRemain> {

    private Long factoryId;
    private Long customerId;
    private String styleNo;
    private FactoryMaterialRemainStatus status;
    private Long bulkShipmentId;

    @Override
    public Specification<FactoryMaterialRemain> toSpec() {
        return Specifications.query(FactoryMaterialRemain.class)
            .and(Objects.nonNull(factoryId), (root, query, builder) -> builder.equal(root.get(FactoryMaterialRemain.Fields.factory).get("id"), factoryId))
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(FactoryMaterialRemain.Fields.customer).get("id"), customerId))
            .and(styleNo != null && !styleNo.isBlank(), (root, query, builder) -> builder.like(root.get(FactoryMaterialRemain.Fields.styleNo), "%" + styleNo.trim() + "%"))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(FactoryMaterialRemain.Fields.status), status))
            .and(Objects.nonNull(bulkShipmentId), (root, query, builder) -> builder.equal(root.get(FactoryMaterialRemain.Fields.bulkShipmentId), bulkShipmentId))
            .getSpec();
    }
}

