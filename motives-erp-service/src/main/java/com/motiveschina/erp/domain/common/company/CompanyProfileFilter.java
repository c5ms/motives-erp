package com.motiveschina.erp.domain.common.company;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class CompanyProfileFilter implements DomainFilter<CompanyProfile> {

    private String name;
    private Boolean isDefault;
    private CompanyProfileStatus status;

    public Specification<CompanyProfile> toSpec() {
        return Specifications.query(CompanyProfile.class)
            .and(StringUtils.isNotBlank(this.name), (root, query, builder) -> builder.like(root.get("name"), "%" + this.name + "%"))
            .and(Objects.nonNull(this.isDefault), (root, query, builder) -> builder.equal(root.get("isDefault"), this.isDefault))
            .and(Objects.nonNull(this.status), (root, query, builder) -> builder.equal(root.get("status"), this.status))
            .getSpec();
    }
}

