package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.domain.delivery.request.DeliveryRequestStatus;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface MaterialPurchaseShipmentRepository extends DomainRepository<MaterialPurchaseShipment, Long> {

    List<MaterialPurchaseShipment> findByDeliveryRequestId(Long deliveryRequestId);

    boolean existsByDeliveryRequestIdAndPurchaseScheduleId(Long deliveryRequestId, Long purchaseScheduleId);

    boolean existsByPurchaseScheduleId(Long purchaseScheduleId);

    @Query("SELECT COALESCE(SUM(m.shipQuantity), 0) FROM MaterialPurchaseShipment m WHERE m.purchaseSchedule.id = :scheduleId AND m.deliveryRequestId IN (SELECT r.id FROM com.motiveschina.erp.domain.delivery.request.DeliveryRequest r WHERE r.status IN :statuses)")
    BigDecimal sumShipQuantityByPurchaseScheduleIdAndDeliveryRequestStatusIn(@Param("scheduleId") Long scheduleId, @Param("statuses") List<DeliveryRequestStatus> statuses);
}
