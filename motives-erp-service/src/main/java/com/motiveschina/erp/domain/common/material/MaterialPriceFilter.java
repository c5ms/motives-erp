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
public final class MaterialPriceFilter implements DomainFilter<MaterialPrice> {

    private Long materialId;
    private String type;
    private String supplierProductNo;
    private String internalMaterialNo;
    private Long supplierId;
    private MaterialPriceStatus status;

    public Specification<MaterialPrice> toSpec() {
        return Specifications.query(MaterialPrice.class)
            .and(Objects.nonNull(this.materialId), (root, query, builder) -> builder.equal(root.get("material").get("id"), this.materialId))
            .and(Objects.nonNull(this.type), (root, query, builder) -> builder.equal(root.get("material").get("type"), this.type))
            .and(StringUtils.isNotBlank(this.supplierProductNo), (root, query, builder) -> builder.like(root.get("material").get("supplierMaterialNo"), "%" + this.supplierProductNo + "%"))
            .and(StringUtils.isNotBlank(this.internalMaterialNo), (root, query, builder) -> builder.like(root.get("material").get("internalMaterialNo"), "%" + this.internalMaterialNo + "%"))
            .and(Objects.nonNull(this.supplierId), (root, query, builder) -> builder.equal(root.get("material").get("supplier").get("id"), this.supplierId))
            .and(Objects.nonNull(this.status), (root, query, builder) -> builder.equal(root.get("status"), this.status))
            .getSpec();
    }
}
