package com.motiveschina.erp.domain.bulk.order;

import com.motiveschina.erp.domain.shared.no.No;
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
    @EntityGraph(value = BulkOrder.GRAPH_WITH_DETAILS, type = EntityGraph.EntityGraphType.LOAD)
    Page<BulkOrder> findAll(@Nullable Specification<BulkOrder> spec, @NotNull Pageable pageable);

    @Query("SELECT s FROM BulkOrder s WHERE  s.customer.id = :customerId AND s.status IN :statuses AND (:styleNo IS NULL OR s.styleNo = :styleNo)")
    List<BulkOrder> findOrdersForCustomer(@Param("customerId") Long customerId, @Param("styleNo") String styleNo, @Param("statuses") List<BulkOrderStatus> statuses);

    @Query("SELECT s FROM BulkOrder s WHERE s.status IN :statuses")
    List<BulkOrder> findByStatusIn(@Param("statuses") List<BulkOrderStatus> statuses);

    @Query("SELECT s FROM BulkOrder s WHERE s.no = :no")
    java.util.Optional<BulkOrder> findByNo(@Param("no") No no);

    @Query("SELECT s FROM BulkOrder s WHERE s.budgetId = :budgetId")
    List<BulkOrder> findByBulkBudgetId(@Param("budgetId") Long budgetId);

    @Query("SELECT s FROM BulkOrder s WHERE s.bomId = :bomId")
    List<BulkOrder> findByBulkBomId(@Param("bomId") Long bomId);

    @Query("SELECT s FROM BulkOrder s WHERE s.technicId = :technicId")
    List<BulkOrder> findByTechnicManualId(@Param("technicId") Long technicId);

}
