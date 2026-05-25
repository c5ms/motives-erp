package com.motiveschina.erp.domain.material.request;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaterialRequestRepository extends DomainRepository<MaterialRequest, Long> {

    List<MaterialRequest> findByBulkOrder_IdAndBulkMaterial_Id(@Param("bulkOrderId") Long bulkOrderId, @Param("bulkMaterialId") Long bulkMaterialId);

    List<MaterialRequest> findByBulkOrder_Id(Long id);

    List<MaterialRequest> findByBulkMaterial_Id(Long id);

    List<MaterialRequest> findByProductionSchedule_Id(Long id);

    List<MaterialRequest> findByReturnId(Long returnId);

    @EntityGraph(attributePaths = {
        MaterialRequest.Fields.material,
        MaterialRequest.Fields.supplier,
        MaterialRequest.Fields.customer,
        MaterialRequest.Fields.style,
        MaterialRequest.Fields.bulkOrder,
        MaterialRequest.Fields.bulkBom,
        MaterialRequest.Fields.bulkMaterial,
        MaterialRequest.Fields.vasBom,
        MaterialRequest.Fields.items
    })
    List<MaterialRequest> findByVasBom_Id(@Param("vasBomId") Long vasBomId);

    @EntityGraph(attributePaths = {
        MaterialRequest.Fields.material,
        MaterialRequest.Fields.supplier,
        MaterialRequest.Fields.customer,
        MaterialRequest.Fields.style,
        MaterialRequest.Fields.bulkOrder,
        MaterialRequest.Fields.bulkBom,
        MaterialRequest.Fields.bulkMaterial,
        MaterialRequest.Fields.vasBom,
        MaterialRequest.Fields.items
    })
    List<MaterialRequest> findByBulkBom_Id(@Param("bulkBomId") Long bulkBomId);

    boolean existsByBulkMaterial_IdAndIsPurchased(Long bulkMaterialId, boolean isPurchased);

    @NotNull
    @EntityGraph(attributePaths = {
        MaterialRequest.Fields.material,
        MaterialRequest.Fields.supplier,
        MaterialRequest.Fields.customer,
        MaterialRequest.Fields.style,
        MaterialRequest.Fields.bulkOrder,
        MaterialRequest.Fields.bulkBom,
        MaterialRequest.Fields.bulkMaterial,
        MaterialRequest.Fields.vasBom,
        MaterialRequest.Fields.items
    })
    Page<MaterialRequest> findAll(@Nullable Specification<MaterialRequest> spec, @NotNull Pageable pageable);

    @EntityGraph(attributePaths = {
        MaterialRequest.Fields.material,
        MaterialRequest.Fields.supplier,
        MaterialRequest.Fields.customer,
        MaterialRequest.Fields.style,
        MaterialRequest.Fields.bulkOrder,
        MaterialRequest.Fields.bulkBom,
        MaterialRequest.Fields.bulkMaterial,
        MaterialRequest.Fields.vasBom,
        MaterialRequest.Fields.items
    })
    @Query("SELECT r FROM MaterialRequest r WHERE r.id = :id")
    Optional<MaterialRequest> findByIdWithDetail(@Param("id") Long id);

    @Query("SELECT DISTINCT ps.factory FROM ProductionSchedule ps WHERE ps.bulkOrder.id = :bulkOrderId AND ps.factory IS NOT NULL")
    List<com.motiveschina.erp.domain.sys.partner.Factory> findFactoriesByBulkOrderId(@Param("bulkOrderId") Long bulkOrderId);

    void deleteByProductionSchedule_Id(Long scheduleId);

    @Query("DELETE FROM MaterialRequestItem i WHERE i.productionScheduleItem.id = :productionScheduleItemId")
    @org.springframework.data.jpa.repository.Modifying
    void deleteItemsByProductionScheduleItemId(@Param("productionScheduleItemId") Long productionScheduleItemId);

    @Query("SELECT r FROM MaterialRequest r " +
        "WHERE r.bulkMaterial.id IN :bulkMaterialIds " +
        "AND r.bulkOrder.id IN :bulkOrderIds " +
        "AND (r.isReady IS NULL OR r.isReady = false) " +
        "ORDER BY r.id ASC")
    List<MaterialRequest> findByBulkMaterialIdInAndBulkOrderIds(
        @Param("bulkMaterialIds") List<Long> bulkMaterialIds,
        @Param("bulkOrderIds") List<Long> bulkOrderIds);

    @Query("SELECT r FROM MaterialRequest r " +
        "WHERE r.bulkMaterial.id = :bulkMaterialId " +
        "AND r.bulkOrder.id = :bulkOrderId " +
        "ORDER BY r.id ASC")
    List<MaterialRequest> findByBulkMaterialIdAndBulkOrderId(
        @Param("bulkMaterialId") Long bulkMaterialId,
        @Param("bulkOrderId") Long bulkOrderId);

    @Query("SELECT r FROM MaterialRequest r " +
        "WHERE r.factory.id = :factoryId " +
        "AND r.bulkMaterial.id = :bulkMaterialId " +
        "AND r.bulkOrder.id = :bulkOrderId " +
        "ORDER BY r.id ASC")
    List<MaterialRequest> findByFactoryIdAndBulkMaterialIdAndBulkOrderId(
        @Param("factoryId") Long factoryId,
        @Param("bulkMaterialId") Long bulkMaterialId,
        @Param("bulkOrderId") Long bulkOrderId);
}
