package com.motiveschina.erp.domain.material.receipt;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Objects;

@Getter
@Builder
public final class MaterialReceiptFilter implements DomainFilter<MaterialReceipt> {

    private MaterialReceiptType type;
    private Long factoryId;
    private String no;
    private LocalDate receiveDateStart;
    private LocalDate receiveDateEnd;
    private MaterialReceiptStatus status;

    @Override
    public Specification<MaterialReceipt> toSpec() {
        return Specifications.query(MaterialReceipt.class)
            .and(Objects.nonNull(type), (root, query, builder) -> builder.equal(root.get(MaterialReceipt.Fields.type), type))
            .and(Objects.nonNull(factoryId), (root, query, builder) -> builder.equal(root.get(MaterialReceipt.Fields.factory).get("id"), factoryId))
            .and(Objects.nonNull(no), (root, query, builder) -> builder.like(root.get(MaterialReceipt.Fields.no).get("value"), "%" + no + "%"))
            .and(Objects.nonNull(receiveDateStart), (root, query, builder) -> builder.greaterThanOrEqualTo(root.get(MaterialReceipt.Fields.receiveDate), receiveDateStart))
            .and(Objects.nonNull(receiveDateEnd), (root, query, builder) -> builder.lessThanOrEqualTo(root.get(MaterialReceipt.Fields.receiveDate), receiveDateEnd))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(MaterialReceipt.Fields.status), status))
            .getSpec();
    }
}
