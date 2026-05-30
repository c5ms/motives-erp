package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BulkShipmentRepository extends DomainRepository<BulkShipment, Long> {

    List<BulkShipment> findByShipmentOrderId(Long shipmentOrderId);

    List<BulkShipment> findByShipmentOrderIdIn(List<Long> shipmentOrderIds);

    List<BulkShipment> findByLogisticsAcceptanceId(Long logisticsAcceptanceId);

    List<BulkShipment> findByCustomsAcceptanceId(Long customsAcceptanceId);

    // 找可用于出运委托的走货计划：同客户、未提出运委托、已确认
    @Query("SELECT s FROM BulkShipment s " +
        "WHERE s.customer.id = :customerId " +
        "AND s.shipmentOrderId IS NULL " +
        "AND s.status = 'EFFECTIVE'")
    List<BulkShipment> findAvailableBulkShipmentsForShipmentOrder(@Param("customerId") Long customerId);

    // 检查是否存在"最后一次走货"且已走货完成（用于判断排产交付状态）
    @Query("SELECT COUNT(s) > 0 FROM BulkShipment s " +
        "WHERE s.productionSchedule.id = :scheduleId " +
        "AND s.isFinal = true " +
        "AND s.isShipped = true")
    boolean existsFinalShipmentCompleted(@Param("scheduleId") Long scheduleId);

    @Query("select count(b) > 0 from BulkShipment b where b.productionSchedule.id = ?1")
    boolean existsByProductionScheduleId(Long productionScheduleId);

    /**
     * 该大货订单下是否已有「最后一次走货」（excludeId 为当前编辑的走货 id，新建传 null）
     */
    @Query("select count(b) > 0 from BulkShipment b where b.bulkOrder.id = :bulkOrderId and b.isFinal = true and (:excludeId is null or b.id != :excludeId)")
    boolean existsFinalByBulkOrderIdExcept(@Param("bulkOrderId") Long bulkOrderId, @Param("excludeId") Long excludeId);

    @Query("SELECT COUNT(b) FROM BulkShipment b WHERE b.emlHead.id = :emlHeadId")
    long countByEmlHeadId(@Param("emlHeadId") Long emlHeadId);

    List<BulkShipment> findByBulkCost_Id(Long costId);

    @Query("SELECT s FROM BulkShipment s " +
        "LEFT JOIN FETCH s.settlementCompany " +
        "LEFT JOIN FETCH s.paymentFactory " +
        "LEFT JOIN FETCH s.productionSchedule ps " +
        "LEFT JOIN FETCH ps.bulkOrder " +
        "LEFT JOIN FETCH ps.contract " +
        "WHERE s.bulkCost.id = :costId")
    List<BulkShipment> findByBulkCost_IdWithDetails(@Param("costId") Long costId);

    @Query("SELECT s FROM BulkShipment s " +
        "LEFT JOIN FETCH s.style st " +
        "LEFT JOIN FETCH s.productionSchedule ps " +
        "WHERE s.productionSchedule.contract.id = :contractId AND s.status = 'EFFECTIVE' AND s.settlementId IS NULL")
    List<BulkShipment> findAvailableForSettlementByContractId(@Param("contractId") Long contractId);

    List<BulkShipment> findBySettlementId(Long settlementId);

    int countBySettlementId(Long settlementId);

    // ====== 关税结算相关查询 ======

    List<BulkShipment> findByTariffSettlementId(Long tariffSettlementId);

    int countByTariffSettlementId(Long tariffSettlementId);

    // 规则：关税结算可用出货单：成本单已提交生效、出货单已提交(status=EFFECTIVE)、未绑定关税结算(tariffSettlementId=null)、客户匹配
    @Query("SELECT s FROM BulkShipment s " +
        "WHERE s.customer.id = :customerId " +
        "AND s.bulkCost.status = 'EFFECTIVE' " +
        "AND s.status = 'EFFECTIVE' " +
        "AND s.tariffSettlementId IS NULL")
    List<BulkShipment> findAvailableForTariffSettlement(@Param("customerId") Long customerId);

    @Query("SELECT s FROM BulkShipment s " +
        "WHERE s.customer.id = :customerId " +
        "AND s.bulkCost.status = 'EFFECTIVE' " +
        "AND s.status = 'EFFECTIVE' " +
        "AND s.tariffSettlementId IS NULL " +
        "AND (:shipDateStart IS NULL OR s.shipDate >= :shipDateStart) " +
        "AND (:shipDateEnd IS NULL OR s.shipDate < :shipDateEnd)")
    List<BulkShipment> findAvailableForTariffSettlementWithDateRange(
        @Param("customerId") Long customerId,
        @Param("shipDateStart") java.time.LocalDate shipDateStart,
        @Param("shipDateEnd") java.time.LocalDate shipDateEnd);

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
}
