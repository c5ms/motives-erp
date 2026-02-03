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
public final class MaterialSampleOrderFilter implements DomainFilter<MaterialSampleOrder> {

    private Long customerId;
    private MaterialCategory category;
    private MaterialSampleOrderStatus status;
    private List<MaterialSampleOrderStatus> statusIn;

    @Override
    public Specification<MaterialSampleOrder> toSpec() {
        return Specifications.query(MaterialSampleOrder.class)
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(MaterialSampleOrder.Fields.customer).get("id"), customerId))
            .and(Objects.nonNull(category), (root, query, builder) -> builder.equal(root.get(MaterialSampleOrder.Fields.category), category))
            .and(CollectionUtils.isNotEmpty(statusIn), (root, query, builder) -> root.get(MaterialSampleOrder.Fields.status).in(statusIn))
            .and(CollectionUtils.isEmpty(statusIn) && Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(MaterialSampleOrder.Fields.status), status))
            .getSpec();
    }
}
