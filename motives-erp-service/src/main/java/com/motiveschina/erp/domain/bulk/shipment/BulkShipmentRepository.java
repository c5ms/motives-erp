package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BulkShipmentRepository extends DomainRepository<BulkShipment, Long> {

    List<BulkShipment> findByDeliveryRequestId(Long deliveryRequestId);

    List<BulkShipment> findByDeliveryRequestIdIn(List<Long> deliveryRequestIds);

    List<BulkShipment> findByDeliveryBookingId(Long deliveryBookingId);

    List<BulkShipment> findByCustomsDeclarationId(Long customsDeclarationId);

    // 找可用于出运委托的走货计划：同客户、未提出运委托、已确认、加工合同公司与seller一致
    @Query("SELECT s FROM BulkShipment s " +
           "LEFT JOIN s.productionSchedule ps " +
           "LEFT JOIN ps.contract c " +
           "WHERE s.customer.id = :customerId " +
           "AND s.deliveryRequestId IS NULL " +
           "AND s.status = 'EFFECTIVE' " +
           "AND c.company.id = :sellerId")
    List<BulkShipment> findAvailableBulkShipmentsForDeliveryRequest(@Param("customerId") Long customerId, @Param("sellerId") Long sellerId);

    @Query("select coalesce(sum(b.shipQuantity), 0) from BulkShipment b where b.productionSchedule.id = :scheduleId and b.status = :status")
    Integer sumQuantityByProductionScheduleIdAndStatus(@Param("scheduleId") Long scheduleId, @Param("status") BulkShipmentStatus status);

    @Query("select count(b) > 0 from BulkShipment b where b.productionSchedule.id = ?1 and b.status = ?2 and b.isFinal = true")
    boolean existsByProductionScheduleIdAndStatus(Long productionScheduleId, BulkShipmentStatus status);

    // 检查是否存在"最后一次走货"且已走货完成（用于判断排产交付状态）
    @Query("SELECT COUNT(s) > 0 FROM BulkShipment s " +
           "WHERE s.productionSchedule.id = :scheduleId " +
           "AND s.isFinal = true " +
           "AND s.isShipped = true")
    boolean existsFinalShipmentCompleted(@Param("scheduleId") Long scheduleId);

    @Query("select count(b) > 0 from BulkShipment b where b.productionSchedule.id = ?1")
    boolean existsByProductionScheduleId(Long productionScheduleId);

    /** 该大货订单下是否已有「最后一次走货」（excludeId 为当前编辑的走货 id，新建传 null） */
    @Query("select count(b) > 0 from BulkShipment b where b.bulkOrder.id = :bulkOrderId and b.isFinal = true and (:excludeId is null or b.id != :excludeId)")
    boolean existsFinalByBulkOrderIdExcept(@Param("bulkOrderId") Long bulkOrderId, @Param("excludeId") Long excludeId);

    @Query("SELECT COUNT(b) FROM BulkShipment b WHERE b.emlHead.id = :emlHeadId")
    long countByEmlHeadId(@Param("emlHeadId") Long emlHeadId);

    List<BulkShipment> findByCustomer_IdAndStyle_IdAndBulkCostIsNullAndStatus(Long customerId, Long styleId, BulkShipmentStatus status);

    List<BulkShipment> findByBulkCost_Id(Long costId);

    @Query("SELECT s FROM BulkShipment s " +
           "LEFT JOIN FETCH s.settlementCompany " +
           "LEFT JOIN FETCH s.paymentFactory " +
           "LEFT JOIN FETCH s.productionSchedule ps " +
           "LEFT JOIN FETCH ps.bulkOrder " +
           "LEFT JOIN FETCH ps.contract " +
           "WHERE s.bulkCost.id = :costId")
    List<BulkShipment> findByBulkCost_IdWithDetails(@Param("costId") Long costId);

    @Query("SELECT s FROM BulkShipment s WHERE s.customer.id = :customerId AND s.style.id = :styleId AND s.outboundFactory.id = :factoryId AND s.status = 'EFFECTIVE' AND s.settlementId IS NULL")
    List<BulkShipment> findAvailableForSettlement(@Param("customerId") Long customerId, @Param("styleId") Long styleId, @Param("factoryId") Long factoryId);

    @Query("SELECT s FROM BulkShipment s " +
           "LEFT JOIN FETCH s.style st " +
           "LEFT JOIN FETCH s.productionSchedule ps " +
           "WHERE s.productionSchedule.contract.id = :contractId AND s.status = 'EFFECTIVE' AND s.settlementId IS NULL")
    List<BulkShipment> findAvailableForSettlementByContractId(@Param("contractId") Long contractId);

    List<BulkShipment> findBySettlementId(Long settlementId);

    @Query("SELECT s FROM BulkShipment s " +
           "WHERE s.customer.id = :customerId " +
           "AND s.style.id = :styleId " +
           "AND s.bulkCost IS NULL " +
           "AND s.status = 'EFFECTIVE' " +
           "AND s.isSettled = true " +
           "AND s.isShipped = true")
    List<BulkShipment> findAvailableForCost(@Param("customerId") Long customerId, @Param("styleId") Long styleId);

    @Query("SELECT s FROM BulkShipment s LEFT JOIN FETCH s.items WHERE s.productionSchedule.id = :scheduleId AND s.status = :status")
    List<BulkShipment> findByProductionScheduleIdAndStatus(@Param("scheduleId") Long scheduleId, @Param("status") BulkShipmentStatus status);

    @Query("SELECT s FROM BulkShipment s " +
           "LEFT JOIN FETCH s.bulkCost " +
           "LEFT JOIN FETCH s.customer " +
           "LEFT JOIN FETCH s.style " +
           "LEFT JOIN FETCH s.settlementCompany " +
           "LEFT JOIN FETCH s.productionSchedule ps " +
           "LEFT JOIN FETCH ps.bulkOrder bo " +
           "LEFT JOIN FETCH bo.budget " +
           "LEFT JOIN FETCH ps.contract c " +
           "LEFT JOIN FETCH c.productionFactory " +
           "LEFT JOIN FETCH s.emlHead " +
           "WHERE s.id IN :ids")
    List<BulkShipment> findByIdsWithDetails(@Param("ids") List<Long> ids);
}
