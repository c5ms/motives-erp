package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BulkShipmentRepository extends DomainRepository<BulkShipment, Long> {

    List<BulkShipment> findByDeliveryRequestId(Long deliveryRequestId);

    List<BulkShipment> findByDeliveryBookingId(Long deliveryBookingId);

    List<BulkShipment> findByCusExpDecId(Long cusExpDecId);

    // 找可用于报关委托的走货计划
    @Query("SELECT s FROM BulkShipment s WHERE s.cusExpRequestId IS NULL")
    List<BulkShipment> findAvailableBulkShipmentsForCusExpRequest();

    // 找可用于出运委托的走货计划：同客户、未提出运委托（无 deliveryRequestId）、草稿
    @Query("SELECT s FROM BulkShipment s WHERE s.customer.id = :customerId AND s.deliveryRequestId IS NULL AND s.status = 'DRAFT'")
    List<BulkShipment> findAvailableBulkShipmentsForDeliveryRequest(@Param("customerId") Long customerId);

    @Modifying
    @Query("update BulkShipment b set b.status = ?2 where b.deliveryBookingId = ?1")
    void updateStatusByDeliveryBookingId(Long deliveryBookingId, BulkShipmentStatus status);

    @Query("select coalesce(sum(b.shipQuantity), 0) from BulkShipment b where b.productionScheduleId = :scheduleId and b.status = :status")
    Integer sumQuantityByProductionScheduleIdAndStatus(@Param("scheduleId") Long scheduleId, @Param("status") BulkShipmentStatus status);

    @Query("select count(b) > 0 from BulkShipment b where b.productionScheduleId = ?1 and b.status = ?2 and b.isFinal = true")
    boolean existsByProductionScheduleIdAndStatus(Long productionScheduleId, BulkShipmentStatus status);

    @Query("SELECT COUNT(b) FROM BulkShipment b WHERE b.emlHead.id = :emlHeadId")
    long countByEmlHeadId(@Param("emlHeadId") Long emlHeadId);
}
