package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class BulkShipmentFilter implements DomainFilter<BulkShipment> {

    private String no;
    private Long customerId;
    private String invoiceNo;

    @Override
    public Specification<BulkShipment> toSpec() {
        return Specifications.query(BulkShipment.class)
            .and(StringUtils.isNotBlank(no),
                (root, query, builder) -> builder.like(root.get(BulkShipment.Fields.no).as(String.class), "%" + no.trim() + "%"))
            .and(Objects.nonNull(customerId),
                (root, query, builder) -> builder.equal(root.get(BulkShipment.Fields.customer).get("id"), customerId))
            .and(StringUtils.isNotBlank(invoiceNo),
                (root, query, builder) -> builder.like(root.get(BulkShipment.Fields.invoiceNo), "%" + invoiceNo.trim() + "%"))
            .getSpec();
    }
}
