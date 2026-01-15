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
public final class FactoryMaterialReturnFilter implements DomainFilter<FactoryMaterialReturn> {

    private Long factoryId;
    private String no;
    private LocalDate verifyDateStart;
    private LocalDate verifyDateEnd;
    private FactoryMaterialReturnStatus status;

    @Override
    public Specification<FactoryMaterialReturn> toSpec() {
        return Specifications.query(FactoryMaterialReturn.class)
            .and(Objects.nonNull(factoryId), (root, query, builder) -> builder.equal(root.get(FactoryMaterialReturn.Fields.factory).get("id"), factoryId))
            .and(Objects.nonNull(no), (root, query, builder) -> builder.like(root.get(FactoryMaterialReturn.Fields.no).get("value"), "%" + no + "%"))
            .and(Objects.nonNull(verifyDateStart), (root, query, builder) -> builder.greaterThanOrEqualTo(root.get(FactoryMaterialReturn.Fields.verifyDate), verifyDateStart))
            .and(Objects.nonNull(verifyDateEnd), (root, query, builder) -> builder.lessThanOrEqualTo(root.get(FactoryMaterialReturn.Fields.verifyDate), verifyDateEnd))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(FactoryMaterialReturn.Fields.status), status))
            .getSpec();
    }
}
