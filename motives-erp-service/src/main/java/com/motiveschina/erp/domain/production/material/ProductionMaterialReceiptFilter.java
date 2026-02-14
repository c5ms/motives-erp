package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Objects;

@Getter
@Builder
public final class ProductionMaterialReceiptFilter implements DomainFilter<ProductionMaterialReceipt> {

    private Long factoryId;
    private String no;
    private LocalDate receiveDateStart;
    private LocalDate receiveDateEnd;
    private ProductionMaterialReceiptStatus status;

    @Override
    public Specification<ProductionMaterialReceipt> toSpec() {
        return Specifications.query(ProductionMaterialReceipt.class)
            .and(Objects.nonNull(factoryId), (root, query, builder) -> builder.equal(root.get(ProductionMaterialReceipt.Fields.factory).get("id"), factoryId))
            .and(Objects.nonNull(no), (root, query, builder) -> builder.like(root.get(ProductionMaterialReceipt.Fields.no).get("value"), "%" + no + "%"))
            .and(Objects.nonNull(receiveDateStart), (root, query, builder) -> builder.greaterThanOrEqualTo(root.get(ProductionMaterialReceipt.Fields.receiveDate), receiveDateStart))
            .and(Objects.nonNull(receiveDateEnd), (root, query, builder) -> builder.lessThanOrEqualTo(root.get(ProductionMaterialReceipt.Fields.receiveDate), receiveDateEnd))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(ProductionMaterialReceipt.Fields.status), status))
            .getSpec();
    }
}
