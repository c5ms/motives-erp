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

    private String nameCn;
    private Boolean isDefault;

    public Specification<CompanyProfile> toSpec() {
        return Specifications.query(CompanyProfile.class)
            .and(StringUtils.isNotBlank(this.nameCn), (root, query, builder) -> builder.like(root.get("nameCn"), "%" + this.nameCn + "%"))
            .and(Objects.nonNull(this.isDefault), (root, query, builder) -> builder.equal(root.get("isDefault"), this.isDefault))
            .getSpec();
    }
}

