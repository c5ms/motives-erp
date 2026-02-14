package com.motiveschina.erp.domain.bulk.technic;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class BulkTechnicFilter implements DomainFilter<BulkTechnic> {

    private String no;
    private String styleNo;
    private Long customerId;
    private BulkTechnicStatus status;

    @Override
    public Specification<BulkTechnic> toSpec() {
        return Specifications.query(BulkTechnic.class)
            .and(StringUtils.isNotBlank(no),
                (root, query, builder) -> builder.like(root.get("no").as(String.class), "%" + no + "%"))
            .and(StringUtils.isNotBlank(styleNo),
                (root, query, builder) -> builder.like(root.get("styleNo"), "%" + styleNo + "%"))
            .and(Objects.nonNull(customerId),
                (root, query, builder) -> builder.equal(root.get("customer").get("id"), customerId))
            .and(Objects.nonNull(status),
                (root, query, builder) -> builder.equal(root.get("status"), status))
            .getSpec();
    }
}
