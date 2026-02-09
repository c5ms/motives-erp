package com.motiveschina.erp.domain.logistics.request;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryRequestRepository extends DomainRepository<DeliveryRequest, Long> {

    Optional<DeliveryRequest> findByBulkShipmentId(Long bulkShipmentId);

    List<DeliveryRequest> findByDeliveryOrderId(Long deliveryOrderId);

    List<DeliveryRequest> findByStatus(DeliveryRequestStatus status, Sort sort);
}
