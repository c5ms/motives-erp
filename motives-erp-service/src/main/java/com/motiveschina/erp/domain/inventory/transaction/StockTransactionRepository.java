package com.motiveschina.erp.domain.inventory.transaction;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * 库存交易仓储 - 库存数量由本表 changeQty 汇总得出（入库为正，出库为负）
 */
@Repository
public interface StockTransactionRepository extends DomainRepository<StockTransaction, Long> {

    List<StockTransaction> findByDirectionAndBizAndMaterialReceipt_Id(StockTransactionType direction, StockTransactionBiz biz, Long materialReceiptId);

    @Query("SELECT COUNT(t) > 0 FROM StockTransaction t WHERE t.stock.id = :stockId " +
        "AND t.direction = com.motiveschina.erp.domain.inventory.transaction.StockTransactionType.OUT " +
        "AND t.id > :afterTransactionId")
    boolean hasOutTransactionAfter(@Param("stockId") Long stockId, @Param("afterTransactionId") Long afterTransactionId);

    @Query("SELECT COALESCE(SUM(t.changeQty), 0) FROM StockTransaction t WHERE t.stock.id = :stockId")
    BigDecimal sumChangeQtyByStockId(@Param("stockId") Long stockId);

    @Query("SELECT COUNT(t) FROM StockTransaction t WHERE t.stock.id = :stockId")
    long countByStockId(@Param("stockId") Long stockId);

    Optional<StockTransaction> findTopByStock_IdAndDirectionOrderByIdDesc(Long stockId, StockTransactionType direction);

    List<StockTransaction> findByStock_IdOrderByIdDesc(Long stockId);

    /**
     * 按库存 v2 调拨单查询调拨出库交易（用于调拨撤销）
     */
    List<StockTransaction> findByDirectionAndBizAndStockTransferOrder_Id(StockTransactionType direction, StockTransactionBiz biz, Long stockTransferOrderId);

    /**
     * 按调拨计划查询出库交易（同厂即收后删除计划时撤销用）
     */
    List<StockTransaction> findByDirectionAndBizAndMaterialTransfer_Id(StockTransactionType direction, StockTransactionBiz biz, Long materialTransferId);

    /**
     * 样衣签收：按签收单查 IN 交易（撤销用）
     */
    List<StockTransaction> findByDirectionAndBizAndSampleOrderReceipt_Id(StockTransactionType direction, StockTransactionBiz biz, Long sampleOrderReceiptId);

    /**
     * 样衣领用：按领用单查 OUT 交易（撤销用）
     */
    List<StockTransaction> findByDirectionAndBizAndSampleUsage_Id(StockTransactionType direction, StockTransactionBiz biz, Long sampleUsageId);

    /**
     * 样衣交付：按交付单查 OUT 交易（撤销用）
     */
    List<StockTransaction> findByDirectionAndBizAndSampleOrderDelivery_Id(StockTransactionType direction, StockTransactionBiz biz, Long sampleOrderDeliveryId);

    /**
     * 工厂核料：按退料单查 OUT 交易（撤销用）
     */
    List<StockTransaction> findByDirectionAndBizAndProductionReturn_Id(StockTransactionType direction, StockTransactionBiz biz, Long productionMaterialReturnId);

    /**
     * 采购退料：按收料条目 ID 查找对应的入库交易（用于找到对应 Stock）
     */
    Optional<StockTransaction> findByDirectionAndBizAndMaterialBatch_Id(StockTransactionType direction, StockTransactionBiz biz, Long materialBatchId);

    /**
     * 按生产计划+物料查入库交易（采购收料入库）
     */
    @Query("SELECT t FROM StockTransaction t " +
        "WHERE t.direction = :direction " +
        "AND t.productionSchedule.id = :productionScheduleId " +
        "AND t.stock.material.id = :materialId")
    List<StockTransaction> findByDirectionAndProductionScheduleIdAndMaterialId(
        @Param("direction") StockTransactionType direction,
        @Param("productionScheduleId") Long productionScheduleId,
        @Param("materialId") Long materialId);

    /**
     * 按工厂+物料+大货订单查入库交易（调拨入库）
     */
    @Query("SELECT t FROM StockTransaction t " +
        "WHERE t.direction = :direction " +
        "AND t.stock.factory.id = :factoryId " +
        "AND t.stock.material.id = :materialId " +
        "AND t.stock.bulkOrder.id = :bulkOrderId")
    List<StockTransaction> findByDirectionAndFactoryIdAndMaterialIdAndBulkOrderId(
        @Param("direction") StockTransactionType direction,
        @Param("factoryId") Long factoryId,
        @Param("materialId") Long materialId,
        @Param("bulkOrderId") Long bulkOrderId);

    List<StockTransaction> findByDirectionAndBizAndSampleGarmentBorrowOrder_Id(StockTransactionType direction, StockTransactionBiz biz, Long borrowOrderId);

    @Query("SELECT COUNT(t) > 0 FROM StockTransaction t WHERE t.stock.id = :stockId " +
        "AND t.direction = :direction " +
        "AND t.biz = :biz " +
        "AND t.id > :afterTransactionId")
    boolean existsByDirectionAndBizAndStock_IdAndIdGreaterThan(
        @Param("direction") StockTransactionType direction,
        @Param("biz") StockTransactionBiz biz,
        @Param("stockId") Long stockId,
        @Param("afterTransactionId") Long afterTransactionId);

    List<StockTransaction> findByDirectionAndBizAndSampleGarmentInboundOrder_Id(StockTransactionType direction, StockTransactionBiz biz, Long inboundOrderId);

    List<StockTransaction> findByDirectionAndBizAndSampleGarmentOutboundOrder_Id(StockTransactionType direction, StockTransactionBiz biz, Long outboundOrderId);
}
