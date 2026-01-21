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
public final class CustomerFilter implements DomainFilter<Customer> {

    private String name;
    private String shortName;
    private PartnerStatus status;

    @Override
    public Specification<Customer> toSpec() {
        return Specifications.query(Customer.class)
            .and(StringUtils.isNotBlank(name),
                (root, query, builder) -> builder.like(root.get("name"), "%" + name + "%"))
            .and(StringUtils.isNotBlank(shortName),
                (root, query, builder) -> builder.like(root.get("shortName"), "%" + shortName + "%"))
            .and(Objects.nonNull(status),
                (root, query, builder) -> builder.equal(root.get("status"), status))
            .getSpec();
    }
}
