package com.motiveschina.erp.domain.bulk.order;

import com.motiveschina.erp.domain.shared.no.OrderNo;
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

@Repository
public interface BulkOrderRepository extends DomainRepository<BulkOrder, Long> {

    @NotNull
    @EntityGraph(attributePaths = {
        BulkOrder.Fields.quotation,
        BulkOrder.Fields.customer,
        BulkOrder.Fields.factory,
        BulkOrder.Fields.budget,
        BulkOrder.Fields.budgetItem,
        BulkOrder.Fields.bom
    })
    Page<BulkOrder> findAll(@Nullable Specification<BulkOrder> spec, @NotNull Pageable pageable);

    @Query("SELECT s FROM BulkOrder s WHERE s.no = :no")
    java.util.Optional<BulkOrder> findByNo(@Param("no") OrderNo no);

    // 找可用于预算的有效订单（排除已关联预算的订单）
    @Query("SELECT s FROM BulkOrder s WHERE s.customer.id = :customerId AND s.status IN :statuses AND (:styleNo IS NULL OR s.styleNo = :styleNo) AND s.id NOT IN :excludeOrderIds")
    List<BulkOrder> findAvailableOrdersForBudget(@Param("customerId") Long customerId, @Param("styleNo") String styleNo, @Param("statuses") List<BulkOrderStatus> statuses, @Param("excludeOrderIds") List<Long> excludeOrderIds);

    // 找可用于 BOM 的有效订单（未关联 BOM 的订单）
    @Query("SELECT s FROM BulkOrder s WHERE s.customer.id = :customerId AND s.status IN :statuses AND (:styleNo IS NULL OR s.styleNo = :styleNo) AND s.bom IS NULL")
    List<BulkOrder> findAvailableOrdersForBom(@Param("customerId") Long customerId, @Param("styleNo") String styleNo, @Param("statuses") List<BulkOrderStatus> statuses);

    // 找可用于工艺书的有效订单（未关联工艺书的订单）
    @Query("SELECT s FROM BulkOrder s WHERE s.customer.id = :customerId AND s.status IN :statuses AND (:styleNo IS NULL OR s.styleNo = :styleNo) AND s.technicId IS NULL")
    List<BulkOrder> findAvailableOrdersForTechnic(@Param("customerId") Long customerId, @Param("styleNo") String styleNo, @Param("statuses") List<BulkOrderStatus> statuses);

    // 找已关联 BOM 的订单（用于查询已绑定 BOM 的订单列表）
    @Query("SELECT s FROM BulkOrder s WHERE s.bom.id = :bomId")
    List<BulkOrder> findByBulkBomId(@Param("bomId") Long bomId);

    // 找已关联工艺书的订单（用于查询已绑定工艺书的订单列表）
    @Query("SELECT s FROM BulkOrder s WHERE s.technicId = :technicId")
    List<BulkOrder> findByBulkTechnicId(@Param("technicId") Long technicId);
}
