package com.motiveschina.erp.domain.material.transfer;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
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
public final class MaterialTransferFilter implements DomainFilter<MaterialTransfer> {

    private Long supplierId;
    private Long bulkOrderId;
    private String bulkOrderNo;
    private LocalDate deliveryDateFrom;
    private LocalDate deliveryDateTo;
    private Long inventoryTransferOrderId;
    private Boolean inventoryTransferOrderIdIsNull;
    private Long materialId;
    private Long sourceFactoryId;
    private Long targetFactoryId;

    @Override
    public Specification<MaterialTransfer> toSpec() {
        return Specifications.query(MaterialTransfer.class)
            .and(Objects.nonNull(supplierId), (root, query, builder) -> builder.equal(root.get(MaterialTransfer.Fields.supplier).get("id"), supplierId))
            .and(Objects.nonNull(bulkOrderId), (root, query, builder) -> builder.equal(root.get(MaterialTransfer.Fields.bulkOrderId), bulkOrderId))
            .and(StringUtils.isNotBlank(bulkOrderNo), (root, query, builder) -> {
                var bulkOrderSubquery = query.subquery(String.class);
                var bulkOrderRoot = bulkOrderSubquery.from(BulkOrder.class);
                bulkOrderSubquery.select(bulkOrderRoot.get("no").as(String.class))
                    .where(builder.equal(bulkOrderRoot.get("id"), root.get(MaterialTransfer.Fields.bulkOrderId)));
                return builder.like(bulkOrderSubquery, "%" + bulkOrderNo + "%");
            })
            .and(Objects.nonNull(deliveryDateFrom), (root, query, builder) -> builder.greaterThanOrEqualTo(root.get(MaterialTransfer.Fields.deliveryDate), deliveryDateFrom))
            .and(Objects.nonNull(deliveryDateTo), (root, query, builder) -> builder.lessThanOrEqualTo(root.get(MaterialTransfer.Fields.deliveryDate), deliveryDateTo))
            .and(Objects.nonNull(inventoryTransferOrderId), (root, query, builder) -> builder.equal(root.get(MaterialTransfer.Fields.inventoryTransferOrderId), inventoryTransferOrderId))
            .and(Boolean.TRUE.equals(inventoryTransferOrderIdIsNull), (root, query, builder) -> builder.isNull(root.get(MaterialTransfer.Fields.inventoryTransferOrderId)))
            .and(Objects.nonNull(materialId), (root, query, builder) -> builder.equal(root.get(MaterialTransfer.Fields.material).get("id"), materialId))
            .and(Objects.nonNull(sourceFactoryId), (root, query, builder) -> builder.equal(root.get(MaterialTransfer.Fields.originalFactory).get("id"), sourceFactoryId))
            .and(Objects.nonNull(targetFactoryId), (root, query, builder) -> builder.equal(root.get(MaterialTransfer.Fields.receiveFactory).get("id"), targetFactoryId))
            .getSpec();
    }
}

