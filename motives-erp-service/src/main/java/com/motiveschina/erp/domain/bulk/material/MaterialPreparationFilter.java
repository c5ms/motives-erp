package com.motiveschina.erp.domain.bulk.material;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;

import java.util.Objects;

@Getter
@Builder
public final class MaterialPreparationFilter implements DomainFilter<MaterialPreparation> {

    private Long customerId;
    private String styleNo;
    private MaterialPreparationStatus status;

    @Override
    public org.springframework.data.jpa.domain.Specification<MaterialPreparation> toSpec() {
        return Specifications.query(MaterialPreparation.class)
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(MaterialPreparation.Fields.customer).get("id"), customerId))
            .and(Objects.nonNull(styleNo), (root, query, builder) -> builder.equal(root.get(MaterialPreparation.Fields.styleNo), styleNo))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(MaterialPreparation.Fields.status), status))
            .getSpec();
    }
}


