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

    private Long purchaseOrderId;

    private String purchaseOrderNo;

    private String purchaseContractNo;

    private SettlementBizType type;

    private SettlementStatus status;

    @Override
    public Specification<Settlement> toSpec() {
        return Specifications.query(Settlement.class)
            .and(Objects.nonNull(purchaseOrderId), (root, query, builder) -> builder.equal(root.get(Settlement.Fields.purchaseOrderId), purchaseOrderId))
            .and(StringUtils.isNotBlank(purchaseOrderNo), (root, query, builder) -> builder.like(root.get(Settlement.Fields.purchaseOrderNo), "%" + purchaseOrderNo + "%"))
            .and(StringUtils.isNotBlank(purchaseContractNo), (root, query, builder) -> builder.like(root.get(Settlement.Fields.purchaseContractNo), "%" + purchaseContractNo + "%"))
            .and(Objects.nonNull(type), (root, query, builder) -> builder.equal(root.get(Settlement.Fields.type), type))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(Settlement.Fields.status), status))
            .getSpec();
    }
}

