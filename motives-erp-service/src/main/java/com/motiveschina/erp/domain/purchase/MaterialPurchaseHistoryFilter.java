package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Objects;

@Getter
@Builder
public final class MaterialPurchaseHistoryFilter implements DomainFilter<MaterialPurchaseHistory> {

    private Long supplierId;
    private Long supplierMaterialId;
    private Long salesOrderId;
    private Long salesOrderItemId;
    private Long materialPurchaseOrderId;
    private LocalDate startDate;
    private LocalDate endDate;

    @Override
    public Specification<MaterialPurchaseHistory> toSpec() {
        return Specifications.query(MaterialPurchaseHistory.class)
            .and(Objects.nonNull(this.supplierId), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseHistory.Fields.supplier).get("id"), this.supplierId))
            .and(Objects.nonNull(this.supplierMaterialId), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseHistory.Fields.supplierMaterial).get("id"), this.supplierMaterialId))
            .and(Objects.nonNull(this.salesOrderId), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseHistory.Fields.salesOrderId), this.salesOrderId))
            .and(Objects.nonNull(this.salesOrderItemId), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseHistory.Fields.salesOrderItemId), this.salesOrderItemId))
            .and(Objects.nonNull(this.materialPurchaseOrderId), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseHistory.Fields.materialPurchaseOrder).get("id"), this.materialPurchaseOrderId))
            .and(Objects.nonNull(this.startDate), (root, query, builder) -> builder.greaterThanOrEqualTo(root.get(MaterialPurchaseHistory.Fields.purchaseDate), this.startDate))
            .and(Objects.nonNull(this.endDate), (root, query, builder) -> builder.lessThanOrEqualTo(root.get(MaterialPurchaseHistory.Fields.purchaseDate), this.endDate))
            .getSpec();
    }
}
