package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Objects;

@Getter
@Builder
public final class MaterialPurchaseFilter implements DomainFilter<MaterialPurchase> {

    private Long supplierId;
    private Long receiveFactoryId;
    private MaterialCategory materialCategory;
    private Long bulkOrderId;
    private String bulkOrderNo;
    private MaterialPurchaseStatus status;
    private LocalDate deliveryDateFrom;
    private LocalDate deliveryDateTo;

    @Override
    public Specification<MaterialPurchase> toSpec() {
        return Specifications.query(MaterialPurchase.class)
            .and(Objects.nonNull(supplierId), (root, query, builder) -> builder.equal(root.get(MaterialPurchase.Fields.supplier).get("id"), supplierId))
            .and(Objects.nonNull(receiveFactoryId), (root, query, builder) -> builder.equal(root.get(MaterialPurchase.Fields.receiveFactory).get("id"), receiveFactoryId))
            .and(Objects.nonNull(materialCategory), (root, query, builder) -> builder.equal(root.get(MaterialPurchase.Fields.materialCategory), materialCategory))
            .and(Objects.nonNull(bulkOrderId), (root, query, builder) -> builder.equal(root.get(MaterialPurchase.Fields.bulkOrderId), bulkOrderId))
            .and(StringUtils.isNotBlank(bulkOrderNo), (root, query, builder) -> {
                var bulkOrderSubquery = query.subquery(String.class);
                var bulkOrderRoot = bulkOrderSubquery.from(BulkOrder.class);
                bulkOrderSubquery.select(bulkOrderRoot.get("no").as(String.class))
                    .where(builder.equal(bulkOrderRoot.get("id"), root.get(MaterialPurchase.Fields.bulkOrderId)));
                return builder.like(bulkOrderSubquery, "%" + bulkOrderNo + "%");
            })
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(MaterialPurchase.Fields.status), status))
            .and(Objects.nonNull(deliveryDateFrom), (root, query, builder) -> builder.greaterThanOrEqualTo(root.get(MaterialPurchase.Fields.deliveryDate), deliveryDateFrom))
            .and(Objects.nonNull(deliveryDateTo), (root, query, builder) -> builder.lessThanOrEqualTo(root.get(MaterialPurchase.Fields.deliveryDate), deliveryDateTo))
            .getSpec();
    }
}
