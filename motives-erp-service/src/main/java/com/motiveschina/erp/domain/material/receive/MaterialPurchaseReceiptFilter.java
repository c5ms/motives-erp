package com.motiveschina.erp.domain.material.receive;

import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import jakarta.persistence.criteria.JoinType;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Objects;

@Getter
@Builder
public final class MaterialPurchaseReceiptFilter implements DomainFilter<MaterialPurchaseReceipt> {

    private No no;
    private String keyword;
    private LocalDate receiveDateStart;
    private LocalDate receiveDateEnd;
    private MaterialPurchaseReceiptStatus status;

    @Override
    public Specification<MaterialPurchaseReceipt> toSpec() {
        return Specifications.query(MaterialPurchaseReceipt.class)
            .and(Objects.nonNull(no), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseReceipt.Fields.no), no.toString()))
            .and(StringUtils.isNotBlank(keyword), (root, query, builder) -> {
                var supplierJoin = root.join(MaterialPurchaseReceipt.Fields.supplier, JoinType.LEFT);
                return builder.or(
                    builder.like(root.get(MaterialPurchaseReceipt.Fields.no).as(String.class), "%" + keyword + "%"),
                    builder.like(supplierJoin.get("shortName"), "%" + keyword + "%")
                );
            })
            .and(Objects.nonNull(receiveDateStart), (root, query, builder) -> builder.greaterThanOrEqualTo(root.get(MaterialPurchaseReceipt.Fields.receiveDate), receiveDateStart))
            .and(Objects.nonNull(receiveDateEnd), (root, query, builder) -> builder.lessThanOrEqualTo(root.get(MaterialPurchaseReceipt.Fields.receiveDate), receiveDateEnd))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseReceipt.Fields.status), status))
            .getSpec();
    }
}
