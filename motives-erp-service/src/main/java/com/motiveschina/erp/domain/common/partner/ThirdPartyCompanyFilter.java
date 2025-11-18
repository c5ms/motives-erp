package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

@Getter
@Builder
public final class ThirdPartyCompanyFilter implements DomainFilter<ThirdPartyCompany> {

    private String fullName;
    private ThirdPartyCompanyStatus status;

    public Specification<ThirdPartyCompany> toSpec() {
        return Specifications.query(ThirdPartyCompany.class)
            .and(StringUtils.isNotBlank(this.fullName), (root, query, builder) -> builder.like(root.get("fullName"), "%" + this.fullName + "%"))
            .and(this.status != null, (root, query, builder) -> builder.equal(root.get("status"), this.status))
            .getSpec();
    }
}


