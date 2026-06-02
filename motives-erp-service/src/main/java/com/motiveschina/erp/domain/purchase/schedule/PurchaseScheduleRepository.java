package com.motiveschina.erp.domain.purchase.schedule;

import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseScheduleRepository extends DomainRepository<PurchaseSchedule, Long> {

    List<PurchaseSchedule> findBySupplierIdAndPurchaseOrderIsNull(@Param("supplierId") Long supplierId);

    List<PurchaseSchedule> findByRequestId(Long requestId);

    long countByBulkMaterial_Id(Long bulkMaterialId);

    boolean existsByBulkOrder_Id(Long bulkOrderId);

    boolean existsByBulkMaterial_Id(Long bulkMaterialId);

    List<PurchaseSchedule> findByPurchaseOrder_Id(Long orderId);

    @Query("SELECT ps FROM PurchaseSchedule ps " +
           "LEFT JOIN FETCH ps.bulkOrder bo " +
           "LEFT JOIN FETCH bo.productionFactory " +
           "LEFT JOIN FETCH bo.productionSchedule pSchedule " +
           "LEFT JOIN FETCH pSchedule.factory " +
           "LEFT JOIN FETCH ps.material " +
           "LEFT JOIN FETCH ps.request " +
           "LEFT JOIN FETCH ps.supplier " +
           "LEFT JOIN FETCH ps.customer " +
           "LEFT JOIN FETCH ps.purchaseRequest " +
           "LEFT JOIN FETCH ps.style " +
           "LEFT JOIN FETCH ps.purchaseOrder po " +
           "LEFT JOIN FETCH po.company " +
           "LEFT JOIN FETCH ps.purchasePosition " +
           "WHERE ps.purchaseOrder.id = :orderId")
    List<PurchaseSchedule> findWithAllDetailsByPurchaseOrder_Id(@Param("orderId") Long orderId);

    List<PurchaseSchedule> findAllByPurchaseOrder(PurchaseOrder order);

    List<PurchaseSchedule> findByPurchaseRequest_Id(Long purchaseRequestId);

    void deleteByPurchaseRequest_Id(Long purchaseRequestId);

    List<PurchaseSchedule> findByPurchaseOrderEntryId(Long purchaseOrderEntryId);

    List<PurchaseSchedule> findByBulkMaterial_IdIn(List<Long> bulkMaterialIds);

    List<PurchaseSchedule> findByBulkOrder_IdAndStatus(Long bulkOrderId, PurchaseScheduleStatus status);
}
