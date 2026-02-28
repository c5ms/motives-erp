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

    List<DeliveryRequest> findByStatusAndCustomerId(DeliveryRequestStatus status, Long customerId);

    List<DeliveryRequest> findByStatusAndCustomerIdAndDeliveryBookingIdIsNull(DeliveryRequestStatus status, Long customerId, org.springframework.data.domain.Sort sort);

    // 找可用于订舱委托的交货委托（PENDING 状态，指定客户，未关联订舱委托的）
    @Query("SELECT r FROM DeliveryRequest r WHERE r.status = 'PENDING' AND r.customer.id = :customerId AND r.deliveryBookingId IS NULL ORDER BY r.id ASC")
    List<DeliveryRequest> findAvailableDeliveryRequestsForBooking(@Param("customerId") Long customerId);

    @Modifying
    @Query("update DeliveryRequest r set r.status = ?2 where r.deliveryBookingId = ?1")
    void updateStatusByDeliveryBookingId(Long deliveryBookingId, DeliveryRequestStatus status);
}
