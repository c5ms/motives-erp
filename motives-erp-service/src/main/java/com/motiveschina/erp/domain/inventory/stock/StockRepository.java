package com.motiveschina.erp.domain.inventory.stock;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 库存仓储接口
 */
@Repository
public interface StockRepository extends DomainRepository<Stock, Long> {

    @EntityGraph(attributePaths = {
        Stock.Fields.material,
        Stock.Fields.supplier,
        Stock.Fields.customer,
        Stock.Fields.factory,
        Stock.Fields.warehouse,
        Stock.Fields.bulkOrder,
        Stock.Fields.purchaseRequest,
        Stock.Fields.style,
        Stock.Fields.sampleOrder,
        Stock.Fields.sampleGarmentInboundLine,
        "sampleGarmentInboundLine.order",
        "sampleGarmentInboundLine.order.customer",
        "sampleGarmentInboundLine.order.style",
        Stock.Fields.style + ".customer"
    })
    Page<Stock> findAll(Specification<Stock> spec, @NonNull Pageable pageable);

    @EntityGraph(attributePaths = {
        Stock.Fields.material,
        Stock.Fields.supplier,
        Stock.Fields.customer,
        Stock.Fields.factory,
        Stock.Fields.warehouse,
        Stock.Fields.bulkOrder,
        Stock.Fields.purchaseRequest,
        Stock.Fields.style,
        Stock.Fields.sampleOrder,
        Stock.Fields.sampleGarmentInboundLine,
        "sampleGarmentInboundLine.order",
        "sampleGarmentInboundLine.order.customer",
        "sampleGarmentInboundLine.order.style",
        Stock.Fields.style + ".customer"
    })
    @Query("SELECT s FROM Stock s WHERE s.id = :id")
    Optional<Stock> findByIdForDetail(@Param("id") Long id);

    /**
     * 按采购计划、物料、供应商、工厂查找唯一库存（采购收料合并维度）
     */
    @Query("SELECT s FROM Stock s WHERE s.purchaseSchedule.id = :purchaseId AND s.stockType = :stockType " +
        "AND (s.material.id = :materialId OR (:materialId IS NULL AND s.material IS NULL)) " +
        "AND (s.supplier.id = :supplierId OR (:supplierId IS NULL AND s.supplier IS NULL)) " +
        "AND (s.factory.id = :factoryId OR (:factoryId IS NULL AND s.factory IS NULL))")
    Optional<Stock> findForPurchaseReceipt(@Param("purchaseId") Long purchaseId, @Param("stockType") StockType stockType,
                                           @Param("materialId") Long materialId, @Param("supplierId") Long supplierId, @Param("factoryId") Long factoryId);

    /**
     * 调拨收料时按收料工厂+物料+供应商+类型+大货/客户查是否已有可合并库存
     */
    @Query("SELECT s FROM Stock s WHERE s.factory.id = :receiveFactoryId AND s.material.id = :materialId AND s.supplier.id = :supplierId " +
        "AND s.stockType = :stockType AND s.status = com.motiveschina.erp.domain.inventory.stock.StockStatus.NORMAL " +
        "AND ((:bulkOrderId IS NULL AND s.bulkOrder IS NULL) OR (s.bulkOrder.id = :bulkOrderId)) " +
        "AND ((:customerId IS NULL AND s.customer IS NULL) OR (s.customer.id = :customerId))")
    Optional<Stock> findForTransferReceive(@Param("receiveFactoryId") Long receiveFactoryId, @Param("materialId") Long materialId,
                                           @Param("supplierId") Long supplierId, @Param("stockType") StockType stockType,
                                           @Param("bulkOrderId") Long bulkOrderId, @Param("customerId") Long customerId);

    /**
     * 样衣库存：按款查（状态正常，用于领用/交付扣减）
     */
    @Query("SELECT s FROM Stock s WHERE s.stockType = com.motiveschina.erp.domain.inventory.stock.StockType.SAMPLE_GARMENT " +
        "AND s.status = com.motiveschina.erp.domain.inventory.stock.StockStatus.NORMAL AND s.style.id = :styleId ORDER BY s.id")
    List<Stock> findSampleGarmentByStyleId(@Param("styleId") Long styleId);

    /**
     * 样衣库存：按款+客户查一条（签收时合并到同一条）
     */
    @Query("SELECT s FROM Stock s WHERE s.stockType = com.motiveschina.erp.domain.inventory.stock.StockType.SAMPLE_GARMENT " +
        "AND s.status = com.motiveschina.erp.domain.inventory.stock.StockStatus.NORMAL AND s.style.id = :styleId " +
        "AND ((:customerId IS NULL AND s.customer IS NULL) OR (s.customer.id = :customerId))")
    Optional<Stock> findSampleGarmentByStyleIdAndCustomerId(@Param("styleId") Long styleId, @Param("customerId") Long customerId);

    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM Stock s WHERE s.purchaseSchedule.id = :scheduleId")
    boolean existsByPurchaseSchedule_Id(@Param("scheduleId") Long scheduleId);

    /**
     * 大货物料：按大货单+工厂查正常状态库存（工厂核料单创建时用）
     */
    @Query("SELECT s FROM Stock s WHERE s.bulkOrder.id = :bulkOrderId AND s.factory.id = :factoryId " +
        "AND s.status = com.motiveschina.erp.domain.inventory.stock.StockStatus.NORMAL ORDER BY s.id")
    List<Stock> findNormalByBulkOrderIdAndFactoryId(@Param("bulkOrderId") Long bulkOrderId, @Param("factoryId") Long factoryId);
}
