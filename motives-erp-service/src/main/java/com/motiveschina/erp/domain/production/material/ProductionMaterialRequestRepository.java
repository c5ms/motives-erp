package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductionMaterialRequestRepository extends DomainRepository<ProductionMaterialRequest, Long> {

    List<ProductionMaterialRequest> findByScheduleId(Long scheduleId);

    @Query("SELECT r FROM ProductionMaterialRequest r WHERE r.returnDoc.id = :returnId")
    List<ProductionMaterialRequest> findByReturnId(@Param("returnId") Long returnId);

    void deleteByScheduleId(Long scheduleId);

    @Modifying
    @Query("DELETE FROM ProductionMaterialRequestItem i WHERE i.productionScheduleItem.id = :productionScheduleItemId")
    void deleteItemsByProductionScheduleItemId(@Param("productionScheduleItemId") Long productionScheduleItemId);

    @Query("""
        SELECT r FROM ProductionMaterialRequest r
        JOIN MaterialPurchaseSchedule s ON s.bulkOrder.id = r.schedule.bulkOrder.id
        WHERE r.material.id = :materialId
        AND s.contract.id = :contractId
        AND (r.isReady IS NULL OR r.isReady = false)
        ORDER BY r.id ASC
        """)
    List<ProductionMaterialRequest> findByMaterialIdAndContractId(
        @Param("materialId") Long materialId,
        @Param("contractId") Long contractId);

    @Query("SELECT r FROM ProductionMaterialRequest r " +
           "WHERE r.material.id = :materialId " +
           "AND r.schedule.bulkOrder.id = :bulkOrderId " +
           "AND r.schedule.factory.id = :factoryId")
    Optional<ProductionMaterialRequest> findByMaterialIdAndBulkOrderIdAndFactoryId(
        @Param("materialId") Long materialId,
        @Param("bulkOrderId") Long bulkOrderId,
        @Param("factoryId") Long factoryId);

    List<ProductionMaterialRequest> findByVasBom_Id(Long vasBomId);

    List<ProductionMaterialRequest> findByBulkBom_Id(Long bulkBomId);

    @Query("SELECT r FROM ProductionMaterialRequest r " +
           "WHERE r.material.id = :materialId " +
           "AND r.schedule.bulkOrder.id IN :bulkOrderIds " +
           "AND (r.isReady IS NULL OR r.isReady = false) " +
           "ORDER BY r.id ASC")
    List<ProductionMaterialRequest> findByMaterialIdAndBulkOrderIds(
        @Param("materialId") Long materialId,
        @Param("bulkOrderIds") List<Long> bulkOrderIds);

    /**
     * 查询匹配的产线物料需求（工厂 + 物料 + 订单）
     * 场景：调拨单确认时匹配产线物料需求
     */
    @Query("SELECT r FROM ProductionMaterialRequest r " +
           "WHERE r.factory.id = :factoryId " +
           "AND r.material.id = :materialId " +
           "AND r.bulkOrder.id = :bulkOrderId " +
           "ORDER BY r.id ASC")
    List<ProductionMaterialRequest> findByFactoryIdAndMaterialIdAndBulkOrderId(
        @Param("factoryId") Long factoryId,
        @Param("materialId") Long materialId,
        @Param("bulkOrderId") Long bulkOrderId);

}
