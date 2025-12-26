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
public final class SupplierMaterialFilter implements DomainFilter<SupplierMaterial> {

    private String name;
    private MaterialCategory category;
    private String subcategory;
    private Long supplierId;
    private Long materialId;
    private String materialName;
    private String supplierProductNo;
    private SupplierMaterialStatus status;

    public Specification<SupplierMaterial> toSpec() {
        return Specifications.query(SupplierMaterial.class)
            .and(StringUtils.isNotBlank(this.name), (root, query, builder) -> builder.like(root.get("name"), "%" + this.name + "%"))
            .and(Objects.nonNull(this.category), (root, query, builder) -> builder.equal(root.get("category"), this.category))
            .and(StringUtils.isNotBlank(this.subcategory), (root, query, builder) -> builder.equal(root.get("subcategory"), this.subcategory))
            .and(Objects.nonNull(this.supplierId), (root, query, builder) -> builder.equal(root.get("supplierId"), this.supplierId))
            .and(Objects.nonNull(this.materialId), (root, query, builder) -> builder.equal(root.get("materialId"), this.materialId))
            .and(StringUtils.isNotBlank(this.materialName), (root, query, builder) -> {
                var materialSubquery = query.subquery(Long.class);
                var materialRoot = materialSubquery.from(Material.class);
                materialSubquery.select(materialRoot.get("id"));
                materialSubquery.where(builder.like(materialRoot.get("name"), "%" + this.materialName + "%"));
                return builder.in(root.get("materialId")).value(materialSubquery);
            })
            .and(StringUtils.isNotBlank(this.supplierProductNo), (root, query, builder) -> builder.like(root.get("supplierProductNo"), "%" + this.supplierProductNo + "%"))
            .and(Objects.nonNull(this.status), (root, query, builder) -> builder.equal(root.get("status"), this.status))
            .getSpec();
    }
}
