package com.motiveschina.erp.domain.common.user;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Objects;

@Getter
@Builder
public final class DingUserFilter implements DomainFilter<DingUser> {

    private List<Long> deptIds;
    private String name;
    private Boolean active;

    @Override
    public Specification<DingUser> toSpec() {
        return Specifications.query(DingUser.class)
            .and(Objects.nonNull(deptIds) && !deptIds.isEmpty(),
                (root, query, builder) -> root.get("deptId").in(deptIds))
            .and(StringUtils.isNotBlank(name),
                (root, query, builder) -> builder.like(root.get("name"), "%" + name + "%"))
            .and(Objects.nonNull(active),
                (root, query, builder) -> builder.equal(root.get("active"), active))
            .getSpec();
    }
}


