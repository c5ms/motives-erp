package com.motiveschina.erp.domain.plan.bulk;

import com.motiveschina.erp.domain.order.BulkPlanStatus;
import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class BulkPlanFilter implements DomainFilter<BulkPlan> {

    private Long customerId;
    private String styleNo;
    private String name;
    private BulkPlanStatus status;

    @Override
    public Specification<BulkPlan> toSpec() {
        return Specifications.query(BulkPlan.class)
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(BulkPlan.Fields.customer).get("id"), customerId))
            .and(StringUtils.isNotBlank(styleNo), (root, query, builder) -> builder.like(root.get(BulkPlan.Fields.styleNo), "%" + styleNo + "%"))
            .and(StringUtils.isNotBlank(name), (root, query, builder) -> builder.like(root.get(BulkPlan.Fields.name), "%" + name + "%"))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(BulkPlan.Fields.status), status))
            .getSpec();
    }
}
