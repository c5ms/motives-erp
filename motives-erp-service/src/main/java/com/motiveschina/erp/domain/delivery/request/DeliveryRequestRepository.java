package com.motiveschina.erp.domain.delivery.request;

import com.motiveschina.erp.domain.core.model.DeliveryGoodType;
import com.motiveschina.erp.domain.core.model.DeliveryTradeMode;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeliveryRequestRepository extends DomainRepository<DeliveryRequest, Long> {

    List<DeliveryRequest> findByDeliveryBookingId(Long deliveryBookingId);

    List<DeliveryRequest> findByCustomsDeclarationId(Long customsDeclarationId);

    @Query("SELECT r FROM DeliveryRequest r WHERE r.customer.id = :customerId AND r.deliveryBookingId IS NULL AND r.status IN :statuses AND r.goodType = :goodType AND r.tradeMode = :tradeMode ORDER BY r.id ASC")
    List<DeliveryRequest> findAvailableRequestsForBooking(@Param("customerId") Long customerId, @Param("statuses") List<DeliveryRequestStatus> statuses, @Param("goodType") DeliveryGoodType goodType, @Param("tradeMode") DeliveryTradeMode tradeMode);

    @Query("SELECT r FROM DeliveryRequest r WHERE r.customer.id = :customerId AND r.customsDeclarationId IS NULL AND r.customsStatus = 'PENDING' AND r.status IN :statuses AND r.goodType = :goodType AND r.tradeMode = :tradeMode ORDER BY r.id ASC")
    List<DeliveryRequest> findAvailableRequestsForCustomsDeclaration(@Param("customerId") Long customerId, @Param("statuses") List<DeliveryRequestStatus> statuses, @Param("goodType") DeliveryGoodType goodType, @Param("tradeMode") DeliveryTradeMode tradeMode);
}
