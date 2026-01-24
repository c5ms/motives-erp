package com.motiveschina.erp.domain.bulk.bom;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class BulkBomFilter implements DomainFilter<BulkBom> {

    private Long customerId;
    private String styleNo;
    private String name;
    private BulkBomStatus status;

    @Override
    public Specification<BulkBom> toSpec() {
        return Specifications.query(BulkBom.class)
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(BulkBom.Fields.customer).get("id"), customerId))
            .and(StringUtils.isNotBlank(styleNo), (root, query, builder) -> builder.like(root.get(BulkBom.Fields.styleNo), "%" + styleNo + "%"))
            .and(StringUtils.isNotBlank(name), (root, query, builder) -> builder.like(root.get(BulkBom.Fields.name), "%" + name + "%"))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(BulkBom.Fields.status), status))
            .getSpec();
    }
}
