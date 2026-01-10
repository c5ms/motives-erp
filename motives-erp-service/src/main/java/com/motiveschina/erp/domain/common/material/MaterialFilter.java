package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class MaterialFilter implements DomainFilter<Material> {

    private String name;
    private MaterialCategory category;
    private String type;
    private Long supplierId;
    private Long customerId;
    private String supplierProductNo;
    private String internalMaterialNo;
    private String customerMaterialNo;
    private MaterialStatus status;

    public Specification<Material> toSpec() {
        return Specifications.query(Material.class)
            .and(StringUtils.isNotBlank(this.name), (root, query, builder) -> builder.like(root.get("name"), "%" + this.name + "%"))
            .and(Objects.nonNull(this.category), (root, query, builder) -> builder.equal(root.get("category"), this.category))
            .and(StringUtils.isNotBlank(this.type), (root, query, builder) -> builder.equal(root.get("type"), this.type))
            .and(Objects.nonNull(this.supplierId), (root, query, builder) -> builder.equal(root.get("supplier").get("id"), this.supplierId))
            .and(Objects.nonNull(this.customerId), (root, query, builder) -> builder.equal(root.get("customer").get("id"), this.customerId))
            .and(StringUtils.isNotBlank(this.supplierProductNo), (root, query, builder) -> builder.like(root.get("supplierMaterialNo"), "%" + this.supplierProductNo + "%"))
            .and(StringUtils.isNotBlank(this.internalMaterialNo), (root, query, builder) -> builder.like(root.get("internalMaterialNo"), "%" + this.internalMaterialNo + "%"))
            .and(StringUtils.isNotBlank(this.customerMaterialNo), (root, query, builder) -> builder.like(root.get("customerMaterialNo"), "%" + this.customerMaterialNo + "%"))
            .and(Objects.nonNull(this.status), (root, query, builder) -> builder.equal(root.get("status"), this.status))
            .getSpec();
    }
}

