package com.motiveschina.erp.domain.purchasev2;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class PurchaseContractFilter implements DomainFilter<PurchaseContract> {

    private PurchaseContractStatus status;

    @Override
    public Specification<PurchaseContract> toSpec() {
        return Specifications.query(PurchaseContract.class)
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(PurchaseContract.Fields.status), status))
            .getSpec();
    }
}

