package com.motiveschina.erp.domain.material.request;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class MaterialRequestFilter implements DomainFilter<MaterialRequest> {

    private Long customerId;
    private String styleNo;
    private String materialName;
    private Long bulkOrderId;
    private Long bulkMaterialId;
    private Boolean purchaseCompleted;

    @Override
    public Specification<MaterialRequest> toSpec() {
        return Specifications.query(MaterialRequest.class)
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(MaterialRequest.Fields.customer).get("id"), customerId))
            .and(StringUtils.isNotBlank(styleNo), (root, query, builder) -> builder.like(root.get(MaterialRequest.Fields.styleNo), "%" + styleNo + "%"))
            .and(StringUtils.isNotBlank(materialName), (root, query, builder) -> builder.like(root.get(MaterialRequest.Fields.material).get("code"), "%" + materialName + "%"))
            .and(Objects.nonNull(bulkOrderId), (root, query, builder) -> builder.equal(root.get(MaterialRequest.Fields.bulkOrderId), bulkOrderId))
            .and(Objects.nonNull(bulkMaterialId), (root, query, builder) -> builder.equal(root.get(MaterialRequest.Fields.bulkMaterialId), bulkMaterialId))
            .and(Objects.nonNull(purchaseCompleted), (root, query, builder) -> builder.equal(root.get(MaterialRequest.Fields.isCompleted), purchaseCompleted))
            .getSpec();
    }
}
