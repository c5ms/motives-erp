package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class InventoryFilter implements DomainFilter<Inventory> {

    private InventoryStatus status;
    private InventorySource source;
    private InventoryUnitType type;
    private Long materialId;
    private Long supplierId;
    private Long factoryId;
    private Boolean empty;
    private Boolean shared;
    private Boolean locked;
    private String materialName;
    private String styleNo;

    public Specification<Inventory> toSpec() {
        return Specifications.query(Inventory.class)
            .and(Objects.nonNull(this.status), (root, query, builder) -> builder.equal(root.get("status"), this.status))
            .and(Objects.nonNull(this.source), (root, query, builder) -> builder.equal(root.get("ctx").get("source"), this.source))
            .and(Objects.nonNull(this.type), (root, query, builder) -> builder.equal(root.get("unit").get("type"), this.type))
            .and(Objects.nonNull(this.materialId), (root, query, builder) -> builder.equal(root.get("unit").get("material").get("id"), this.materialId))
            .and(Objects.nonNull(this.supplierId), (root, query, builder) -> builder.equal(root.get("unit").get("supplier").get("id"), this.supplierId))
            .and(Objects.nonNull(this.factoryId), (root, query, builder) -> builder.equal(root.get("location").get("factory").get("id"), this.factoryId))
            .and(Objects.nonNull(this.empty), (root, query, builder) -> builder.equal(root.get("empty"), this.empty))
            .and(Objects.nonNull(this.shared), (root, query, builder) -> builder.equal(root.get("shared"), this.shared))
            .and(Objects.nonNull(this.locked), (root, query, builder) -> builder.equal(root.get("locked"), this.locked))
            .and(StringUtils.isNotBlank(this.materialName),
                (root, query, builder) -> builder.like(
                    builder.lower(root.get("unit").get("material").get("invoiceName")),
                    "%" + this.materialName.toLowerCase() + "%"
                ))
            .and(StringUtils.isNotBlank(this.styleNo),
                (root, query, builder) -> builder.like(
                    builder.lower(root.get("ctx").get("styleNo")),
                    "%" + this.styleNo.toLowerCase() + "%"
                ))
            .getSpec();
    }
}

