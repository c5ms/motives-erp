package com.motiveschina.erp.domain.customs.export;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class CusExpRequestFilter implements DomainFilter<CusExpRequest> {

    private String no;
    private Long companyProfileId;
    private CusExpRequestStatus status;

    @Override
    public Specification<CusExpRequest> toSpec() {
        return Specifications.query(CusExpRequest.class)
            .and(StringUtils.isNotBlank(no),
                (root, query, builder) -> builder.like(root.get(CusExpRequest.Fields.no).as(String.class), "%" + no + "%"))
            .and(Objects.nonNull(companyProfileId),
                (root, query, builder) -> builder.equal(root.get(CusExpRequest.Fields.companyProfile).get("id"), companyProfileId))
            .and(Objects.nonNull(status),
                (root, query, builder) -> builder.equal(root.get(CusExpRequest.Fields.status), status))
            .getSpec();
    }
}
