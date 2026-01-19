package com.motiveschina.erp.domain.bulk.budget;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class BulkBudgetFilter implements DomainFilter<BulkBudget> {

    private Long customerId;
    private String styleNo;
    private BulkBudgetStatus status;

    @Override
    public Specification<BulkBudget> toSpec() {
        return Specifications.query(BulkBudget.class)
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(BulkBudget.Fields.customer).get("id"), customerId))
            .and(StringUtils.isNotBlank(styleNo), (root, query, builder) -> builder.like(root.get(BulkBudget.Fields.styleNo), "%" + styleNo + "%"))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(BulkBudget.Fields.status), status))
            .getSpec();
    }
}

