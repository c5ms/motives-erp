package com.motiveschina.erp.domain.material.receive;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Objects;

@Getter
@Builder
public final class MaterialPurchaseReturnFilter implements DomainFilter<MaterialPurchaseReturn> {

    private String no;
    private LocalDate returnDateStart;
    private LocalDate returnDateEnd;
    private MaterialPurchaseReturnStatus status;

    @Override
    public Specification<MaterialPurchaseReturn> toSpec() {
        return Specifications.query(MaterialPurchaseReturn.class)
            .and(Objects.nonNull(no), (root, query, builder) -> builder.like(root.get(MaterialPurchaseReturn.Fields.no).get("value"), "%" + no + "%"))
            .and(Objects.nonNull(returnDateStart), (root, query, builder) -> builder.greaterThanOrEqualTo(root.get(MaterialPurchaseReturn.Fields.returnDate), returnDateStart))
            .and(Objects.nonNull(returnDateEnd), (root, query, builder) -> builder.lessThanOrEqualTo(root.get(MaterialPurchaseReturn.Fields.returnDate), returnDateEnd))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseReturn.Fields.status), status))
            .getSpec();
    }
}
