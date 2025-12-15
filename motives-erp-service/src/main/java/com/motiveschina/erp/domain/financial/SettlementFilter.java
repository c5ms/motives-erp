package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public class SettlementFilter implements DomainFilter<Settlement> {

    private Long purchaseOrderId;

    private SettlementBizType type;

    @Override
    public Specification<Settlement> toSpec() {
        return Specifications.query(Settlement.class)
            .and(Objects.nonNull(purchaseOrderId), (root, query, builder) -> builder.equal(root.get(Settlement.Fields.purchaseOrderId), purchaseOrderId))
            .and(Objects.nonNull(type), (root, query, builder) -> builder.equal(root.get(Settlement.Fields.type), type))
            .getSpec();
    }
}

