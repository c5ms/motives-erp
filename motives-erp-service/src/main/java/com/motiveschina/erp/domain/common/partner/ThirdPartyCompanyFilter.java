package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class ThirdPartyCompanyFilter implements DomainFilter<ThirdPartyCompany> {

    private String name;
    private String shortName;
    private Long excludeId;
    private PartnerStatus status;

    public Specification<ThirdPartyCompany> toSpec() {
        return Specifications.query(ThirdPartyCompany.class)
            .and(StringUtils.isNotBlank(this.name), (root, query, builder) -> builder.like(root.get(ThirdPartyCompany.Fields.name), "%" + this.name + "%"))
            .and(StringUtils.isNotBlank(this.shortName), (root, query, builder) -> builder.like(root.get(ThirdPartyCompany.Fields.shortName), "%" + this.shortName + "%"))
            .and(Objects.nonNull(this.excludeId), (root, query, builder) -> builder.notEqual(root.get("id"), this.excludeId))
            .and(Objects.nonNull(this.status), (root, query, builder) -> builder.equal(root.get(ThirdPartyCompany.Fields.status), this.status))
            .getSpec();
    }
}

