package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends DomainRepository<Inventory, Long> {

    @Query("SELECT i FROM Inventory i WHERE " +
        "i.ctx.bulkOrderId = :bulkOrderId " +
        "AND i.location.factory.id = :factoryId " +
        "AND i.ctx.type = com.motiveschina.erp.domain.inventory.InventoryType.BULK_MATERIAL " +
        "AND i.status = :status " +
        "AND i.empty = false")
    List<Inventory> findBulkMaterial(@Param("bulkOrderId") Long bulkOrderId,
                                     @Param("factoryId") Long factoryId,
                                     @Param("status") InventoryStatus status);

    @Query("SELECT i FROM Inventory i WHERE i.ctx.materialPurchaseId = :purchaseId AND i.ctx.source = :source AND i.ctx.type = :type")
    List<Inventory> findByPurchaseIdAndSourceAndType(@Param("purchaseId") Long purchaseId, @Param("source") InventorySource source, @Param("type") InventoryType type);

    @Query("SELECT i FROM Inventory i WHERE " +
        "i.ctx.type = com.motiveschina.erp.domain.inventory.InventoryType.SAMPLE_GARMENT " +
        "AND i.empty = false AND (i.ctx.customer.id = :customerId OR :customerId IS NULL) " +
        "AND (i.ctx.style.id = :styleId OR :styleId IS NULL)")
    List<Inventory> findAvailableSampleGarment(@Param("customerId") Long customerId, @Param("styleId") Long styleId);

    @Query("SELECT i FROM Inventory i WHERE " +
        "i.ctx.type = com.motiveschina.erp.domain.inventory.InventoryType.SAMPLE_GARMENT " +
        "AND i.empty = false AND i.unit.style.id = :styleId")
    List<Inventory> findSampleGarmentByStyleId(@Param("styleId") Long styleId);

    @Query("SELECT i FROM Inventory i WHERE " +
        "i.ctx.type = com.motiveschina.erp.domain.inventory.InventoryType.SAMPLE_GARMENT " +
        "AND i.empty = false AND i.unit.style.id = :styleId " +
        "AND (i.ctx.customer.id = :customerId OR :customerId IS NULL)")
    Optional<Inventory> findSampleGarmentByStyleIdAndCustomerId(@Param("styleId") Long styleId, @Param("customerId") Long customerId);
}
