package com.motiveschina.erp.domain.delivery.request;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Sort;

import java.util.List;

@Repository
public interface DeliveryRequestRepository extends DomainRepository<DeliveryRequest, Long> {

    List<DeliveryRequest> findByDeliveryBookingId(Long deliveryBookingId);

    List<DeliveryRequest> findByStatusAndCustomerId(DeliveryRequestStatus status, Long customerId);

    List<DeliveryRequest> findByStatusAndCustomerIdAndDeliveryBookingIdIsNull(DeliveryRequestStatus status, Long customerId, Sort sort);

    @Modifying
    @Query("update DeliveryRequest r set r.status = ?2 where r.deliveryBookingId = ?1")
    void updateStatusByDeliveryBookingId(Long deliveryBookingId, DeliveryRequestStatus status);
}
