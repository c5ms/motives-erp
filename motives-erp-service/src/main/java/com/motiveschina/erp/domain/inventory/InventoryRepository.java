package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InventoryRepository extends DomainRepository<Inventory, Long> {

    List<Inventory> findAllByCtx_FactoryMaterialReceiptId(Long receiptId);

    @Query("SELECT i FROM Inventory i WHERE " +
           "i.ctx.bulkOrderId = :bulkOrderId " +
           "AND i.location.factory.id = :factoryId " +
           "AND i.ctx.type = com.motiveschina.erp.domain.inventory.InventoryType.BULK_MATERIAL " +
           "AND i.status = :status " +
           "AND i.empty = false")
    List<Inventory> findBulkMaterial(@Param("bulkOrderId") Long bulkOrderId,
                                     @Param("factoryId") Long factoryId,
                                     @Param("status") InventoryStatus status);

    @Query("SELECT i FROM Inventory i WHERE i.ctx.source = :source AND i.ctx.type = :type AND i.ctx.factoryMaterialReceiptId = :receiptId")
    List<Inventory> findByFactoryMaterialReceiptInventory(@Param("source") InventorySource source, @Param("type") InventoryType type, @Param("receiptId") Long receiptId);

    @Query("SELECT i FROM Inventory i WHERE i.ctx.source = :source AND i.ctx.type = :type AND i.ctx.materialReceiptId = :receiptId")
    List<Inventory> findByMaterialReceiptInventory(@Param("source") InventorySource source, @Param("type") InventoryType type, @Param("receiptId") Long receiptId);
}
