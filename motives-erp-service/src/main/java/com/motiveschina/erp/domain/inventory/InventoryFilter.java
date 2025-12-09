package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.shared.enums.InventoryStatus;
import com.motiveschina.erp.domain.shared.enums.InventoryType;
import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class InventoryFilter implements DomainFilter<Inventory> {

    private InventoryStatus status;
    private InventoryType type;
    private Long materialId;
    private Long styleId;
    private Long bulkOrderId;
    private Long purchaseOrderId;
    private Long supplierId;
    private Long departmentId;
    private Long factoryId;
    private Long warehouseId;
    private Boolean empty;
    private Boolean shared;
    private Boolean locked;

    public Specification<Inventory> toSpec() {
        return Specifications.query(Inventory.class)
            .and(Objects.nonNull(this.status), (root, query, builder) -> builder.equal(root.get("status"), this.status))
            .and(Objects.nonNull(this.type), (root, query, builder) -> builder.equal(root.get("unit").get("type"), this.type))
            .and(Objects.nonNull(this.materialId), (root, query, builder) -> builder.equal(root.get("unit").get("materialId"), this.materialId))
            .and(Objects.nonNull(this.styleId), (root, query, builder) -> builder.equal(root.get("unit").get("styleId"), this.styleId))
            .and(Objects.nonNull(this.bulkOrderId), (root, query, builder) -> builder.equal(root.get("unit").get("bulkOrderId"), this.bulkOrderId))
            .and(Objects.nonNull(this.purchaseOrderId), (root, query, builder) -> builder.equal(root.get("unit").get("purchaseOrderId"), this.purchaseOrderId))
            .and(Objects.nonNull(this.supplierId), (root, query, builder) -> builder.or(
                builder.equal(root.get("unit").get("supplierId"), this.supplierId),
                builder.equal(root.get("location").get("supplierId"), this.supplierId)
            ))
            .and(Objects.nonNull(this.departmentId), (root, query, builder) -> builder.or(
                builder.equal(root.get("departmentId"), this.departmentId),
                builder.equal(root.get("location").get("departmentId"), this.departmentId)
            ))
            .and(Objects.nonNull(this.factoryId), (root, query, builder) -> builder.equal(root.get("location").get("factoryId"), this.factoryId))
            .and(Objects.nonNull(this.warehouseId), (root, query, builder) -> builder.equal(root.get("location").get("warehouseId"), this.warehouseId))
            .and(Objects.nonNull(this.empty), (root, query, builder) -> builder.equal(root.get("empty"), this.empty))
            .and(Objects.nonNull(this.shared), (root, query, builder) -> builder.equal(root.get("shared"), this.shared))
            .and(Objects.nonNull(this.locked), (root, query, builder) -> builder.equal(root.get("locked"), this.locked))
            .getSpec();
    }
}
