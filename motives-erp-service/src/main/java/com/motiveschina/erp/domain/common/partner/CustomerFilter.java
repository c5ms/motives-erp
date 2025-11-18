package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.domain.dictionary.BizDictStatus;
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

    private String customerCode;
    private String customerName;
    private BizDictStatus status;

    @Override
    public Specification<Customer> toSpec() {
        return Specifications.query(Customer.class)
            .and(StringUtils.isNotBlank(customerCode),
                (root, query, builder) -> builder.like(root.get("customerCode"), "%" + customerCode + "%"))
            .and(StringUtils.isNotBlank(customerName),
                (root, query, builder) -> builder.like(root.get("customerName"), "%" + customerName + "%"))
            .and(Objects.nonNull(status),
                (root, query, builder) -> builder.equal(root.get("status"), status))
            .getSpec();
    }
}


