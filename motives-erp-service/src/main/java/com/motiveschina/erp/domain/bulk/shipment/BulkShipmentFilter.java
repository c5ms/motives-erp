package com.motiveschina.erp.domain.bulk.shipment;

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
public final class BulkShipmentFilter implements DomainFilter<BulkShipment> {

    private Long bulkOrderId;
    private Long factoryId;
    private LocalDate shipmentDateFrom;
    private LocalDate shipmentDateTo;
    private String no;

    @Override
    public Specification<BulkShipment> toSpec() {
        return Specifications.query(BulkShipment.class)
            .and(Objects.nonNull(bulkOrderId), (root, query, builder) -> builder.equal(root.get(BulkShipment.Fields.bulkOrder).get("id"), bulkOrderId))
            .and(Objects.nonNull(factoryId), (root, query, builder) -> builder.equal(root.get(BulkShipment.Fields.factory).get("id"), factoryId))
            .and(Objects.nonNull(shipmentDateFrom), (root, query, builder) -> builder.greaterThanOrEqualTo(root.get(BulkShipment.Fields.shipmentDate), shipmentDateFrom))
            .and(Objects.nonNull(shipmentDateTo), (root, query, builder) -> builder.lessThanOrEqualTo(root.get(BulkShipment.Fields.shipmentDate), shipmentDateTo))
            .and(StringUtils.isNotBlank(no), (root, query, builder) -> builder.like(root.get(BulkShipment.Fields.no).get("value"), "%" + no + "%"))
            .getSpec();
    }
}