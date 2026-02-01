package com.motiveschina.erp.domain.material.develop;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.Objects;

@Getter
@Builder
public final class MaterialDevApplyFilter implements DomainFilter<MaterialDevApply> {

    private Long customerId;
    private String styleNo;
    private MaterialDevApplyStatus status;
    private List<MaterialDevApplyStatus> statusIn;

    @Override
    public org.springframework.data.jpa.domain.Specification<MaterialDevApply> toSpec() {
        return Specifications.query(MaterialDevApply.class)
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(MaterialDevApply.Fields.customer).get("id"), customerId))
            .and(Objects.nonNull(styleNo), (root, query, builder) -> builder.equal(root.get(MaterialDevApply.Fields.styleNo), styleNo))
            .and(CollectionUtils.isNotEmpty(statusIn), (root, query, builder) -> root.get(MaterialDevApply.Fields.status).in(statusIn))
            .and(CollectionUtils.isEmpty(statusIn) && Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(MaterialDevApply.Fields.status), status))
            .getSpec();
    }
}
