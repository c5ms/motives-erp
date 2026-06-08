package com.motiveschina.erp.domain.shipment.bulk;

import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlHead;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BulkShipmentRepository extends DomainRepository<BulkShipment, Long> {

    @Query("SELECT s FROM BulkShipment s WHERE s.exportOrderId = :id ORDER BY s.shipDate DESC, s.invoiceNo ASC")
    List<BulkShipment> findByExportOrderId(@Param("id") Long exportOrderId);

    List<BulkShipment> findByExportOrderIdIn(List<Long> exportOrderIds);

    List<BulkShipment> findByShipmentBookingId(Long shipmentBookingId);

    List<BulkShipment> findByBulkShipmentOrderId(Long bulkShipmentOrderId);

    // 规则：可用于出货单的走货计划：同客户、同走货日期、已确认、未绑定出货单
    @Query("SELECT s FROM BulkShipment s " +
        "WHERE s.customer.id = :customerId " +
        "AND s.shipDate = :shipDate " +
        "AND s.status = 'EFFECTIVE' " +
        "AND s.bulkShipmentOrderId IS NULL")
    List<BulkShipment> findAvailableForBulkShipmentOrder(@Param("customerId") Long customerId, @Param("shipDate") LocalDate shipDate);

    // 找可用于出口单的走货计划：同客户、未提出口单、已确认
    @Query("SELECT s FROM BulkShipment s " +
        "WHERE s.customer.id = :customerId " +
        "AND s.exportOrderId IS NULL " +
        "AND s.status = 'EFFECTIVE'")
    List<BulkShipment> findAvailableBulkShipmentsForExportOrder(@Param("customerId") Long customerId);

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

    @Query("SELECT COUNT(b) FROM BulkShipment b WHERE b.productionSchedule.id = :scheduleId AND b.isSettled = true AND (:excludeShipmentId IS NULL OR b.id != :excludeShipmentId)")
    long countSettledByScheduleId(@Param("scheduleId") Long scheduleId, @Param("excludeShipmentId") Long excludeShipmentId);

    @Query("SELECT s FROM BulkShipment s " +
        "LEFT JOIN FETCH s.style st " +
        "LEFT JOIN FETCH s.bulkOrder " +
        "LEFT JOIN FETCH s.productionSchedule ps " +
        "WHERE s.productionSchedule.contract.id = :contractId AND s.status = 'EFFECTIVE' AND s.settlementId IS NULL AND s.materialReturnId IS NOT NULL")
    List<BulkShipment> findAvailableForSettlementByContractId(@Param("contractId") Long contractId);

    @Query("SELECT s FROM BulkShipment s " +
        "LEFT JOIN FETCH s.style st " +
        "LEFT JOIN FETCH s.productionSchedule ps " +
        "LEFT JOIN FETCH ps.factory " +
        "LEFT JOIN FETCH s.customer " +
        "LEFT JOIN FETCH s.bulkOrder " +
        "WHERE s.status = 'EFFECTIVE' AND s.materialReturnId IS NULL AND ps.factory.id = :factoryId")
    List<BulkShipment> findAvailableForMaterialReturn(@Param("factoryId") Long factoryId);

    List<BulkShipment> findByMaterialReturnId(Long materialReturnId);

    @Query("""
        SELECT s FROM BulkShipment s
        LEFT JOIN FETCH s.style
        LEFT JOIN FETCH s.bulkOrder
        LEFT JOIN FETCH s.productionSchedule ps
        LEFT JOIN FETCH ps.contract
        WHERE s.settlementId = :settlementId
        """)
    List<BulkShipment> findBySettlementId(@Param("settlementId") Long settlementId);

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

    // 公式：SUM(已完成出口单的走货数量) 按手册项号分组
    @Query("SELECT s.emlItemNo, COALESCE(SUM(s.shipQuantity), 0) FROM BulkShipment s, ExportOrder e " +
        "WHERE s.emlHead.id = :handbookId " +
        "AND s.emlItemNo IS NOT NULL " +
        "AND s.exportOrderId = e.id " +
        "AND e.status = com.motiveschina.erp.domain.shipment.brokerage.ExportOrderStatus.COMPLETED " +
        "GROUP BY s.emlItemNo")
    List<Object[]> sumShipQuantityGroupByEmlItemNo(@Param("handbookId") Long handbookId);

    // 已完成出口单的走货列表（用于单耗计算）
    @Query("SELECT s FROM BulkShipment s, ExportOrder e " +
        "WHERE s.emlHead.id = :handbookId " +
        "AND s.emlItemNo IS NOT NULL " +
        "AND s.exportOrderId = e.id " +
        "AND e.status = com.motiveschina.erp.domain.shipment.brokerage.ExportOrderStatus.COMPLETED")
    List<BulkShipment> findCompletedByEmlHead(@Param("handbookId") Long handbookId);

    // 找出口单涉及的所有手册
    @Query("SELECT DISTINCT s.emlHead FROM BulkShipment s " +
        "WHERE s.exportOrderId = :orderId AND s.emlHead IS NOT NULL")
    List<SasNptsEmlHead> findDistinctEmlHeadsByExportOrderId(@Param("orderId") Long orderId);
}
