package com.motiveschina.erp.domain.bulk.order;

import com.motiveschina.erp.domain.bulk.vas.VasBom;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BulkOrderRepository extends DomainRepository<BulkOrder, Long> {

    @NotNull
    @EntityGraph(attributePaths = {
        BulkOrder.Fields.quotation,
        BulkOrder.Fields.customer,
        BulkOrder.Fields.takingFactory,
        BulkOrder.Fields.budget,
        BulkOrder.Fields.budgetItem,
        BulkOrder.Fields.bom,
        BulkOrder.Fields.style
    })
    Page<BulkOrder> findAll(@Nullable Specification<BulkOrder> spec, @NotNull Pageable pageable);

    @Query("SELECT s FROM BulkOrder s WHERE s.no = :no")
    Optional<BulkOrder> findByNo(@Param("no") OrderNo no);

    // 找可用于预算的有效订单
    @Query("SELECT s FROM BulkOrder s WHERE s.customer.id = :customerId AND s.status IN :statuses AND (:styleId IS NULL OR s.style.id = :styleId) ")
    List<BulkOrder> findAvailableOrdersForBudget(@Param("customerId") Long customerId, @Param("styleId") Long styleId, @Param("statuses") List<BulkOrderStatus> statuses);

    // 找可用于 BOM 的有效订单
    @Query("SELECT s FROM BulkOrder s WHERE s.customer.id = :customerId AND s.status IN :statuses AND (:styleId IS NULL OR s.style.id = :styleId) AND s.bom IS NULL")
    List<BulkOrder> findAvailableOrdersForBom(@Param("customerId") Long customerId, @Param("styleId") Long styleId, @Param("statuses") List<BulkOrderStatus> statuses);

    // 找可用于工艺书的有效订单
    @Query("SELECT s FROM BulkOrder s WHERE s.customer.id = :customerId AND s.status IN :statuses AND (:styleId IS NULL OR s.style.id = :styleId) AND s.technicId IS NULL")
    List<BulkOrder> findAvailableOrdersForTechnic(@Param("customerId") Long customerId, @Param("styleId") Long styleId, @Param("statuses") List<BulkOrderStatus> statuses);

    @Query("SELECT s FROM BulkOrder s WHERE s.bom.id = :bomId")
    List<BulkOrder> findByBulkBomId(@Param("bomId") Long bomId);

    @Query("SELECT s FROM BulkOrder s WHERE s.vasBom.id = :vasBomId")
    List<BulkOrder> findByVasBomId(@Param("vasBomId") Long vasBomId);

    @Query("SELECT COUNT(s) FROM BulkOrder s WHERE s.vasBom.id = :vasBomId")
    int countByVasBomId(@Param("vasBomId") Long vasBomId);

    @Query("SELECT s FROM BulkOrder s WHERE s.customer.id = :customerId AND s.status = 'EFFECTIVE' AND s.style.id = :styleId AND s.vasBom IS NULL")
    List<BulkOrder> findAvailableOrdersForVasBom(@Param("customerId") Long customerId, @Param("styleId") Long styleId);

    @Modifying
    @Query("UPDATE BulkOrder o SET o.vasBom = :vasBom WHERE o.id IN :orderIds")
    void bindOrdersToVasBom(@Param("orderIds") List<Long> orderIds, @Param("vasBom") VasBom vasBom);

    @Modifying
    @Query("UPDATE BulkOrder o SET o.vasBom = NULL WHERE o.id IN :orderIds")
    void unbindOrdersFromVasBom(@Param("orderIds") List<Long> orderIds);

    @Query("SELECT s FROM BulkOrder s WHERE s.technicId = :technicId")
    List<BulkOrder> findByBulkTechnicId(@Param("technicId") Long technicId);

    @Query("SELECT b FROM BulkOrder b WHERE b.style.id = :styleId ORDER BY b.createAt DESC LIMIT 1")
    Optional<BulkOrder> findFirstByStyleIdOrderByCreateAtDesc(@Param("styleId") Long styleId);
}
