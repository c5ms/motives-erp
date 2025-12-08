package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class MaterialRequirementFilter implements DomainFilter<MaterialRequirement> {

    private String orderNo;
    private String customerOrderNo;
    private String styleNo;
    private MaterialCategory materialCategory;
    private String materialName;
    private Long customerId;
    private MaterialRequirementStatus status;

    @Override
    public Specification<MaterialRequirement> toSpec() {
        return Specifications.query(MaterialRequirement.class)
            .and(StringUtils.isNotBlank(orderNo), (root, query, builder) -> builder.like(root.get("orderNo").as(String.class), "%" + orderNo + "%"))
            .and(StringUtils.isNotBlank(customerOrderNo), (root, query, builder) -> builder.like(root.get("customerOrderNo"), "%" + customerOrderNo + "%"))
            .and(StringUtils.isNotBlank(styleNo), (root, query, builder) -> builder.like(root.get("styleNo"), "%" + styleNo + "%"))
            .and(Objects.nonNull(materialCategory), (root, query, builder) -> builder.equal(root.get("materialCategory"), materialCategory))
            .and(StringUtils.isNotBlank(materialName), (root, query, builder) -> builder.like(root.join("material").get("name"), "%" + materialName + "%"))
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.join("customer").get("id"), customerId))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get("status"), status))
            .getSpec();
    }
}
