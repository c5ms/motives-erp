package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface InventoryLogRepository extends DomainRepository<InventoryLog, Long> {

    List<InventoryLog> findByInventoryIdAndWay(Long id, InventoryLogWay inventoryLogWay);

    List<InventoryLog> findByWayAndOperationAndMaterialPurchaseReceiptId(InventoryLogWay way, InventoryLogOperation operation, Long productionMaterialReceiptId);

    List<InventoryLog> findByWayAndOperationAndMaterialPurchaseReceiptItemId(InventoryLogWay way, InventoryLogOperation operation, Long productionMaterialReceiptItemId);

    List<InventoryLog> findByWayAndOperationAndMaterialPurchaseReturnId(InventoryLogWay way, InventoryLogOperation operation, Long materialPurchaseReturnId);

    long countByInventoryIdAndWayAndOperation(Long inventoryId, InventoryLogWay way, InventoryLogOperation operation);

    long countByInventoryId(Long inventoryId);

    @Query("SELECT COALESCE(SUM(l.changeQty), 0) FROM InventoryLog l WHERE l.inventory.id = :inventoryId")
    BigDecimal sumChangeQtyByInventoryId(@Param("inventoryId") Long inventoryId);

    @Query("SELECT COALESCE(SUM(l.changeQty), 0) FROM InventoryLog l WHERE l.inventory.id = :inventoryId")
    BigDecimal sumChangeQtyByInventory(@Param("inventoryId") Long inventoryId);


    List<InventoryLog> findByWayAndOperationAndProductionMaterialReturnId(InventoryLogWay way, InventoryLogOperation operation, Long materialReturnId);

    List<InventoryLog> findByWayAndOperationAndMaterialTransferId(InventoryLogWay way, InventoryLogOperation operation, Long materialTransferId);

    List<InventoryLog> findByWayAndOperationAndSampleReceiptId(InventoryLogWay way, InventoryLogOperation operation, Long sampleReceiptId);

    List<InventoryLog> findByWayAndOperationAndSampleOrderId(InventoryLogWay way, InventoryLogOperation operation, Long sampleOrderId);

    List<InventoryLog> findByWayAndOperationAndSampleOrderReceiptId(InventoryLogWay way, InventoryLogOperation operation, Long sampleOrderReceiptId);

    List<InventoryLog> findByWayAndOperationAndSampleOrderDeliveryId(InventoryLogWay way, InventoryLogOperation operation, Long sampleOrderDeliveryId);

    List<InventoryLog> findByWayAndOperationAndSampleUsageId(InventoryLogWay way, InventoryLogOperation operation, Long sampleUsageId);

    List<InventoryLog> findByInventory_IdOrderByIdAsc(Long inventoryId);

    @Query("SELECT COUNT(l) > 0 FROM InventoryLog l WHERE l.inventory.id = :inventoryId AND l.way = :way AND l.id > :afterLogId")
    boolean hashNewLogAfter(Long inventoryId, Long afterLogId, InventoryLogWay way);

    Optional<InventoryLog> findTopByInventory_IdAndWayOrderByIdDesc(Long inventoryId, InventoryLogWay way);
}
