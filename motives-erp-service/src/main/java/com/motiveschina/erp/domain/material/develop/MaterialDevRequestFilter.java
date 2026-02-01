package com.motiveschina.erp.domain.material.develop;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Objects;

@Getter
@Builder
public final class MaterialDevRequestFilter implements DomainFilter<MaterialDevRequest> {

    private Long applyId;
    private String applyNo;
    private Long customerId;
    private String styleNo;
    private MaterialDevRequestStatus status;
    private List<MaterialDevRequestStatus> statusIn;

    @Override
    public org.springframework.data.jpa.domain.Specification<MaterialDevRequest> toSpec() {
        return Specifications.query(MaterialDevRequest.class)
            .and(Objects.nonNull(applyId), (root, query, builder) -> builder.equal(root.get(MaterialDevRequest.Fields.apply).get("id"), applyId))
            .and(StringUtils.isNotBlank(applyNo), (root, query, builder) -> builder.equal(root.get(MaterialDevRequest.Fields.apply).get("no").as(String.class), applyNo))
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(MaterialDevRequest.Fields.customer).get("id"), customerId))
            .and(Objects.nonNull(styleNo), (root, query, builder) -> builder.equal(root.get(MaterialDevRequest.Fields.styleNo), styleNo))
            .and(CollectionUtils.isNotEmpty(statusIn), (root, query, builder) -> root.get(MaterialDevRequest.Fields.status).in(statusIn))
            .and(CollectionUtils.isEmpty(statusIn) && Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(MaterialDevRequest.Fields.status), status))
            .getSpec();
    }
}
