package com.motiveschina.erp.domain.material.prepare;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;

import java.util.Objects;

@Getter
@Builder
public final class MaterialPrepOrderFilter implements DomainFilter<MaterialPrepOrder> {

    private Long customerId;
    private String styleNo;
    private MaterialPrepOrderStatus status;

    @Override
    public org.springframework.data.jpa.domain.Specification<MaterialPrepOrder> toSpec() {
        return Specifications.query(MaterialPrepOrder.class)
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(MaterialPrepOrder.Fields.customer).get("id"), customerId))
            .and(Objects.nonNull(styleNo), (root, query, builder) -> builder.equal(root.get(MaterialPrepOrder.Fields.styleNo), styleNo))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(MaterialPrepOrder.Fields.status), status))
            .getSpec();
    }
}


