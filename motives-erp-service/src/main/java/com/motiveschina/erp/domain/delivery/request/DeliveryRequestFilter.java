package com.motiveschina.erp.domain.delivery.request;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import jakarta.persistence.criteria.Subquery;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Objects;

@Getter
@Builder
public final class DeliveryRequestFilter implements DomainFilter<DeliveryRequest> {

    private String no;
    private String invoiceNo;
    private Long customerId;
    private String portOfLoading;
    private String portOfDestination;
    private LocalDate shipDateFrom;
    private LocalDate shipDateTo;
    private DeliveryRequestStatus status;

    @Override
    public Specification<DeliveryRequest> toSpec() {
        return Specifications.query(DeliveryRequest.class)
            .and(StringUtils.isNotBlank(no),
                (root, query, builder) -> builder.like(root.get(DeliveryRequest.Fields.no).as(String.class), "%" + no + "%"))
            .and(StringUtils.isNotBlank(invoiceNo),
                (root, query, builder) -> {
                    Subquery<Long> sq = query.subquery(Long.class);
                    var bsRoot = sq.from(BulkShipment.class);
                    sq.select(bsRoot.get("id"));
                    sq.where(
                        builder.equal(bsRoot.get(BulkShipment.Fields.deliveryRequestId), root.get("id")),
                        builder.like(bsRoot.get(BulkShipment.Fields.invoiceNo), "%" + invoiceNo + "%"));
                    return builder.exists(sq);
                })
            .and(Objects.nonNull(customerId),
                (root, query, builder) -> builder.equal(root.get(DeliveryRequest.Fields.customer).get("id"), customerId))
            .and(StringUtils.isNotBlank(portOfLoading),
                (root, query, builder) -> builder.equal(root.get(DeliveryRequest.Fields.portOfLoading), portOfLoading))
            .and(StringUtils.isNotBlank(portOfDestination),
                (root, query, builder) -> builder.equal(root.get(DeliveryRequest.Fields.portOfDestination), portOfDestination))
            .and(Objects.nonNull(shipDateFrom),
                (root, query, builder) -> builder.greaterThanOrEqualTo(root.get(DeliveryRequest.Fields.shipDate), shipDateFrom))
            .and(Objects.nonNull(shipDateTo),
                (root, query, builder) -> builder.lessThanOrEqualTo(root.get(DeliveryRequest.Fields.shipDate), shipDateTo))
            .and(Objects.nonNull(status),
                (root, query, builder) -> builder.equal(root.get(DeliveryRequest.Fields.status), status))
            .getSpec();
    }
}
