package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Objects;

@Getter
@Builder
public final class FactoryMaterialReceiptFilter implements DomainFilter<FactoryMaterialReceipt> {

    private Long factoryId;
    private String no;
    private LocalDate receiptDateStart;
    private LocalDate receiptDateEnd;
    private FactoryMaterialReceiptStatus status;

    @Override
    public Specification<FactoryMaterialReceipt> toSpec() {
        return Specifications.query(FactoryMaterialReceipt.class)
            .and(Objects.nonNull(factoryId), (root, query, builder) -> builder.equal(root.get(FactoryMaterialReceipt.Fields.factory).get("id"), factoryId))
            .and(Objects.nonNull(no), (root, query, builder) -> builder.like(root.get(FactoryMaterialReceipt.Fields.no).get("value"), "%" + no + "%"))
            .and(Objects.nonNull(receiptDateStart), (root, query, builder) -> builder.greaterThanOrEqualTo(root.get(FactoryMaterialReceipt.Fields.receiptDate), receiptDateStart))
            .and(Objects.nonNull(receiptDateEnd), (root, query, builder) -> builder.lessThanOrEqualTo(root.get(FactoryMaterialReceipt.Fields.receiptDate), receiptDateEnd))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(FactoryMaterialReceipt.Fields.status), status))
            .getSpec();
    }
}
