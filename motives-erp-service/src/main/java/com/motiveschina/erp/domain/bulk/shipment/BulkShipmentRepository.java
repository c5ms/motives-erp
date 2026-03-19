package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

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

    @Query("select coalesce(sum(b.shipQuantity), 0) from BulkShipment b where b.productionSchedule.id = :scheduleId and b.status = :status")
    Integer sumQuantityByProductionScheduleIdAndStatus(@Param("scheduleId") Long scheduleId, @Param("status") BulkShipmentStatus status);

    @Query("select count(b) > 0 from BulkShipment b where b.productionSchedule.id = ?1 and b.status = ?2 and b.isFinal = true")
    boolean existsByProductionScheduleIdAndStatus(Long productionScheduleId, BulkShipmentStatus status);

    @Query("select count(b) > 0 from BulkShipment b where b.productionSchedule.id = ?1")
    boolean existsByProductionScheduleId(Long productionScheduleId);

    /** 该大货订单下是否已有「最后一次走货」（excludeId 为当前编辑的走货 id，新建传 null） */
    @Query("select count(b) > 0 from BulkShipment b where b.bulkOrder.id = :bulkOrderId and b.isFinal = true and (:excludeId is null or b.id != :excludeId)")
    boolean existsFinalByBulkOrderIdExcept(@Param("bulkOrderId") Long bulkOrderId, @Param("excludeId") Long excludeId);

    /** 该大货订单下标记为「最后一次走货」的那条（至多一条） */
    Optional<BulkShipment> findFirstByBulkOrder_IdAndIsFinalTrue(Long bulkOrderId);

    @Query("SELECT COUNT(b) FROM BulkShipment b WHERE b.emlHead.id = :emlHeadId")
    long countByEmlHeadId(@Param("emlHeadId") Long emlHeadId);
}
