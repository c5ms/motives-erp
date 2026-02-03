package com.motiveschina.erp.domain.material.develop;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Objects;

@Getter
@Builder
public final class MaterialDevOrderFilter implements DomainFilter<MaterialDevOrder> {

    private Long customerId;
    private MaterialCategory category;
    private MaterialDevOrderStatus status;
    private List<MaterialDevOrderStatus> statusIn;
    private String styleNo;

    @Override
    public Specification<MaterialDevOrder> toSpec() {
        return Specifications.query(MaterialDevOrder.class)
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(MaterialDevOrder.Fields.customer).get("id"), customerId))
            .and(Objects.nonNull(category), (root, query, builder) -> builder.equal(root.get(MaterialDevOrder.Fields.category), category))
            .and(CollectionUtils.isNotEmpty(statusIn), (root, query, builder) -> root.get(MaterialDevOrder.Fields.status).in(statusIn))
            .and(CollectionUtils.isEmpty(statusIn) && Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(MaterialDevOrder.Fields.status), status))
            .and(Objects.nonNull(styleNo) && !styleNo.isBlank(), (root, query, builder) -> builder.like(root.get(MaterialDevOrder.Fields.styleNo), "%" + styleNo + "%"))
            .getSpec();
    }
}
