package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public class SettlementFilter implements DomainFilter<Settlement> {

    private Long purchaserId;

    private String purchaseContractNo;

    private SettlementBizType type;

    private SettlementStatus status;

    @Override
    public Specification<Settlement> toSpec() {
        return Specifications.query(Settlement.class)
            .and(Objects.nonNull(purchaserId), (root, query, builder) -> builder.equal(root.get(Settlement.Fields.purchaserId), purchaserId))
            .and(StringUtils.isNotBlank(purchaseContractNo), (root, query, builder) -> builder.like(root.get(Settlement.Fields.purchaseContractNo), "%" + purchaseContractNo + "%"))
            .and(Objects.nonNull(type), (root, query, builder) -> builder.equal(root.get(Settlement.Fields.type), type))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(Settlement.Fields.status), status))
            .getSpec();
    }
}

