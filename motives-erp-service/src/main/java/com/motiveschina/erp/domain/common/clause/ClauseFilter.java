package com.motiveschina.erp.domain.common.clause;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class ClauseFilter implements DomainFilter<Clause> {

    private String name;
    private ClauseType type;
    private ClauseStatus status;

    public Specification<Clause> toSpec() {
        return Specifications.query(Clause.class)
            .and(StringUtils.isNotBlank(this.name), (root, query, builder) -> builder.like(root.get("name"), "%" + this.name + "%"))
            .and(Objects.nonNull(this.type), (root, query, builder) -> builder.equal(root.get("type"), this.type))
            .and(Objects.nonNull(this.status), (root, query, builder) -> builder.equal(root.get("status"), this.status))
            .getSpec();
    }
}

