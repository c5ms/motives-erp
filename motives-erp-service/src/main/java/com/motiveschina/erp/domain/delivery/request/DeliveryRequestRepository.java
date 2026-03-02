package com.motiveschina.erp.domain.delivery.request;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeliveryRequestRepository extends DomainRepository<DeliveryRequest, Long> {

    List<DeliveryRequest> findByDeliveryBookingId(Long deliveryBookingId);

    // 找可用于订舱委托的出运委托
    @Query("SELECT r FROM DeliveryRequest r WHERE r.customer.id = :customerId AND r.deliveryBookingId IS NULL ORDER BY r.id ASC")
    List<DeliveryRequest> findAvailableRequestsForBooking(@Param("customerId") Long customerId);

    @Modifying
    @Query("update DeliveryRequest r set r.status = ?2 where r.deliveryBookingId = ?1")
    void updateStatusByDeliveryBookingId(Long deliveryBookingId, DeliveryRequestStatus status);
}
