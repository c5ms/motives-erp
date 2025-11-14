package com.motiveschina.erp.domain.common.user;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class UserFilter implements DomainFilter<User> {

    private Long id;
    private String username;
    private String realName;
    private String email;
    private String mobile;
    private Long departmentId;
    private Boolean enabled;

    public Specification<User> toSpec() {
        return Specifications.query(User.class)
            .and(Objects.nonNull(this.id), (root, query, builder) -> builder.equal(root.get("id"), this.id))
            .and(StringUtils.isNotBlank(this.username), (root, query, builder) -> builder.like(root.get("username"), "%" + this.username + "%"))
            .and(StringUtils.isNotBlank(this.realName), (root, query, builder) -> builder.like(root.get("realName"), "%" + this.realName + "%"))
            .and(StringUtils.isNotBlank(this.email), (root, query, builder) -> builder.like(root.get("email"), "%" + this.email + "%"))
            .and(StringUtils.isNotBlank(this.mobile), (root, query, builder) -> builder.like(root.get("mobile"), "%" + this.mobile + "%"))
            .and(Objects.nonNull(this.departmentId), (root, query, builder) -> builder.equal(root.get("departmentId"), this.departmentId))
            .and(Objects.nonNull(this.enabled), (root, query, builder) -> builder.equal(root.get("enabled"), this.enabled))
            .getSpec();
    }
}
