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

    // 采购物料出运的时候缺少一个状态属性表达出运的进展
    @Query("SELECT COALESCE(SUM(m.shipQuantity), 0) FROM MaterialPurchaseShipment m WHERE m.purchaseSchedule.id = :scheduleId AND  m.deliveryRequestId IN (SELECT r.id FROM com.motiveschina.erp.domain.delivery.request.DeliveryRequest r WHERE r.status IN :statuses)")
    BigDecimal sumShipQuantityByPurchaseScheduleIdAndDeliveryRequestStatusIn(@Param("scheduleId") Long scheduleId, @Param("statuses") List<DeliveryRequestStatus> statuses);

    @Query("SELECT COUNT(m) > 0 FROM MaterialPurchaseShipment m WHERE m.contract.id = :contractId")
    boolean existsByContractId(@Param("contractId") Long contractId);

    @Query("SELECT COUNT(m) > 0 FROM MaterialPurchaseShipment m WHERE m.contract.id = :contractId and m.purchaseSchedule.id = :scheduleId")
    boolean existsByContractIdAndScheduleId(@Param("contractId") Long contractId, @Param("scheduleId") Long scheduleId);
}
