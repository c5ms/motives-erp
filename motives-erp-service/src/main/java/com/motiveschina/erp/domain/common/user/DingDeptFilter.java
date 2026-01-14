package com.motiveschina.erp.domain.common.user;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

@Getter
@Builder
public final class DingDeptFilter implements DomainFilter<DingDept> {

    private String name;

    @Override
    public Specification<DingDept> toSpec() {
        return Specifications.query(DingDept.class)
            .and(StringUtils.isNotBlank(this.name), (root, query, builder) -> builder.like(root.get("name"), "%" + this.name + "%"))
            .getSpec();
    }
}
