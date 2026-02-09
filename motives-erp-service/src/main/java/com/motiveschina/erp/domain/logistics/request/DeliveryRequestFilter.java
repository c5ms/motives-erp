package com.motiveschina.erp.domain.logistics.request;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class DeliveryRequestFilter implements DomainFilter<DeliveryRequest> {

    private Long bulkShipmentId;
    private DeliveryRequestStatus status;

    @Override
    public Specification<DeliveryRequest> toSpec() {
        return Specifications.query(DeliveryRequest.class)
            .and(Objects.nonNull(bulkShipmentId),
                (root, query, builder) -> builder.equal(root.get(DeliveryRequest.Fields.bulkShipmentId), bulkShipmentId))
            .and(Objects.nonNull(status),
                (root, query, builder) -> builder.equal(root.get(DeliveryRequest.Fields.status), status))
            .getSpec();
    }
}
