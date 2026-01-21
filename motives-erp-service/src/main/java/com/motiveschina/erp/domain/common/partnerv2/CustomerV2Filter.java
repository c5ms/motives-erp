package com.motiveschina.erp.domain.common.partnerv2;

import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class CustomerV2Filter implements DomainFilter<CustomerV2> {

    private String name;
    private String shortName;
    private PartnerStatus status;

    public Specification<CustomerV2> toSpec() {
        return Specifications.query(CustomerV2.class)
            .and(StringUtils.isNotBlank(this.name), (root, query, builder) -> builder.like(root.get("name"), "%" + this.name + "%"))
            .and(StringUtils.isNotBlank(this.shortName), (root, query, builder) -> builder.like(root.get("shortName"), "%" + this.shortName + "%"))
            .and(Objects.nonNull(this.status), (root, query, builder) -> builder.equal(root.get("status"), this.status))
            .getSpec();
    }
}
