package com.motiveschina.erp.domain.bulk.quotation;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class BulkQuotationFilter implements DomainFilter<BulkQuotation> {

    private String no;
    private Long customerId;
    private String season;
    private String styleNo;
    private String productName;
    private BulkQuotationStatus status;

    @Override
    public Specification<BulkQuotation> toSpec() {
        return Specifications.query(BulkQuotation.class)
            .and(StringUtils.isNotBlank(this.no), (root, query, builder) -> builder.like(builder.toString(root.get("no")), "%" + this.no + "%"))
            .and(Objects.nonNull(this.customerId), (root, query, builder) -> builder.equal(root.get("customer").get("id"), this.customerId))
            .and(StringUtils.isNotBlank(this.season), (root, query, builder) -> builder.like(root.get("season"), "%" + this.season + "%"))
            .and(StringUtils.isNotBlank(this.styleNo), (root, query, builder) -> builder.equal(root.get("styleNo"), this.styleNo))
            .and(StringUtils.isNotBlank(this.productName), (root, query, builder) -> builder.like(root.get("productName"), "%" + this.productName + "%"))
            .and(Objects.nonNull(this.status), (root, query, builder) -> builder.equal(root.get("status"), this.status))
            .getSpec();
    }
}

