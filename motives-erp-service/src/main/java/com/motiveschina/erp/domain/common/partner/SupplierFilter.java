package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.domain.common.dictionary.BizDictStatus;
import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class SupplierFilter implements DomainFilter<Supplier> {


    private String supplierCode;
    private String supplierName;
    private BizDictStatus status;
    private Boolean isDisabled;

    @Override
    public Specification<Supplier> toSpec() {
        return Specifications.query(Supplier.class)
            .and(StringUtils.isNotBlank(this.supplierCode), (root, query, builder) -> builder.like(root.get("supplierCode"), "%" + this.supplierCode + "%"))
            .and(StringUtils.isNotBlank(this.supplierName), (root, query, builder) -> builder.like(root.get("supplierName"), "%" + this.supplierName + "%"))
            .and(Objects.nonNull(this.status), (root, query, builder) -> builder.equal(root.get("status"), this.status))
            .and(Objects.nonNull(this.isDisabled), (root, query, builder) -> builder.equal(root.get("isDisabled"), this.isDisabled))
            .getSpec();
    }
}
