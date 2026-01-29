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

    private String no;
    private Long customerId;
    private String invoiceNo;
    private BulkShipmentType type;
    private String destinationPort;
    private LocalDate createAtStart;
    private LocalDate createAtEnd;

    @Override
    public Specification<BulkShipment> toSpec() {
        return Specifications.query(BulkShipment.class)
            .and(StringUtils.isNotBlank(no),
                (root, query, builder) -> builder.like(root.get("no").as(String.class), "%" + no.trim() + "%"))
            .and(Objects.nonNull(customerId),
                (root, query, builder) -> builder.equal(root.get("customer").get("id"), customerId))
            .and(StringUtils.isNotBlank(invoiceNo),
                (root, query, builder) -> builder.like(root.get("invoiceNo"), "%" + invoiceNo.trim() + "%"))
            .and(Objects.nonNull(type),
                (root, query, builder) -> builder.equal(root.get("type"), type))
            .and(StringUtils.isNotBlank(destinationPort),
                (root, query, builder) -> builder.like(root.get("destinationPort"), "%" + destinationPort.trim() + "%"))
            .and(Objects.nonNull(createAtStart),
                (root, query, builder) -> builder.greaterThanOrEqualTo(root.get("createAt"), createAtStart.atStartOfDay()))
            .and(Objects.nonNull(createAtEnd),
                (root, query, builder) -> builder.lessThan(root.get("createAt"), createAtEnd.plusDays(1).atStartOfDay()))
            .getSpec();
    }
}
