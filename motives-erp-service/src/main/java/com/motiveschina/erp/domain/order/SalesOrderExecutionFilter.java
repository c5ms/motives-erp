package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class SalesOrderExecutionFilter implements DomainFilter<SalesOrderExecution> {

    private Long customerId;
    private String styleNo;
    private String name;
    private SalesOrderExecutionStatus status;

    @Override
    public Specification<SalesOrderExecution> toSpec() {
        return Specifications.query(SalesOrderExecution.class)
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(SalesOrderExecution.Fields.customerId), customerId))
            .and(StringUtils.isNotBlank(styleNo), (root, query, builder) -> builder.like(root.get(SalesOrderExecution.Fields.styleNo), "%" + styleNo + "%"))
            .and(StringUtils.isNotBlank(name), (root, query, builder) -> builder.like(root.get(SalesOrderExecution.Fields.name), "%" + name + "%"))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(SalesOrderExecution.Fields.status), status))
            .getSpec();
    }
}

