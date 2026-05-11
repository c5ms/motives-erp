package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionMaterialRequestRepository extends DomainRepository<ProductionMaterialRequest, Long> {

    @Query("SELECT r FROM ProductionMaterialRequest r LEFT JOIN FETCH r.material LEFT JOIN FETCH r.bulkMaterial LEFT JOIN FETCH r.vasBomItem WHERE r.productionSchedule.id = :scheduleId")
    List<ProductionMaterialRequest> findByProductionSchedule_Id(@Param("scheduleId") Long scheduleId);

    @Query("SELECT r FROM ProductionMaterialRequest r LEFT JOIN FETCH r.material LEFT JOIN FETCH r.bulkMaterial LEFT JOIN FETCH r.vasBomItem WHERE r.returnDoc.id = :returnId")
    List<ProductionMaterialRequest> findByReturnId(@Param("returnId") Long returnId);

    void deleteByProductionSchedule_Id(Long scheduleId);

    @Modifying
    @Query("DELETE FROM ProductionMaterialRequestItem i WHERE i.productionScheduleItem.id = :productionScheduleItemId")
    void deleteItemsByProductionScheduleItemId(@Param("productionScheduleItemId") Long productionScheduleItemId);

    List<ProductionMaterialRequest> findByVasBom_Id(Long vasBomId);

    List<ProductionMaterialRequest> findByBulkBom_Id(Long bulkBomId);

    @Query("SELECT r FROM ProductionMaterialRequest r " +
           "WHERE r.material.id = :materialId " +
           "AND r.productionSchedule.bulkOrder.id IN :bulkOrderIds " +
           "AND (r.isReady IS NULL OR r.isReady = false) " +
           "ORDER BY r.id ASC")
    List<ProductionMaterialRequest> findByMaterialIdAndBulkOrderIds(
        @Param("materialId") Long materialId,
        @Param("bulkOrderIds") List<Long> bulkOrderIds);

    @Query("SELECT r FROM ProductionMaterialRequest r " +
           "WHERE r.bulkMaterial.id IN :bulkMaterialIds " +
           "AND r.productionSchedule.bulkOrder.id IN :bulkOrderIds " +
           "AND (r.isReady IS NULL OR r.isReady = false) " +
           "ORDER BY r.id ASC")
    List<ProductionMaterialRequest> findByBulkMaterialIdInAndBulkOrderIds(
        @Param("bulkMaterialIds") List<Long> bulkMaterialIds,
        @Param("bulkOrderIds") List<Long> bulkOrderIds);

    /**
     * 查询匹配的产线物料需求（BOM物料 + 订单）
     * 场景：调拨单分配产线时按BOM物料锁定范围
     */
    @Query("SELECT r FROM ProductionMaterialRequest r " +
           "WHERE r.bulkMaterial.id = :bulkMaterialId " +
           "AND r.bulkOrder.id = :bulkOrderId " +
           "ORDER BY r.id ASC")
    List<ProductionMaterialRequest> findByBulkMaterialIdAndBulkOrderId(
        @Param("bulkMaterialId") Long bulkMaterialId,
        @Param("bulkOrderId") Long bulkOrderId);

    /**
     * 查询匹配的产线物料需求（工厂 + BOM物料 + 订单）
     * 场景：调拨单确认时按BOM物料匹配产线物料需求
     */
    @Query("SELECT r FROM ProductionMaterialRequest r " +
           "WHERE r.factory.id = :factoryId " +
           "AND r.bulkMaterial.id = :bulkMaterialId " +
           "AND r.bulkOrder.id = :bulkOrderId " +
           "ORDER BY r.id ASC")
    List<ProductionMaterialRequest> findByFactoryIdAndBulkMaterialIdAndBulkOrderId(
        @Param("factoryId") Long factoryId,
        @Param("bulkMaterialId") Long bulkMaterialId,
        @Param("bulkOrderId") Long bulkOrderId);

}
