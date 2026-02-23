package com.motiveschina.erp.domain.bulk.budget;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BulkBudgetItemRepository extends DomainRepository<BulkBudgetItem, Long> {

    @Query("SELECT item FROM BulkBudgetItem item WHERE item.budget.id = :budgetId")
    List<BulkBudgetItem> findByBudgetId(@Param("budgetId") Long budgetId);

    @Query("SELECT item FROM BulkBudgetItem item WHERE item.bulkOrder.id = :bulkOrderId")
    List<BulkBudgetItem> findByBulkOrderId(@Param("bulkOrderId") Long bulkOrderId);

    @Query("SELECT DISTINCT i.bulkOrder.id FROM BulkBudgetItem i")
    List<Long> findOrderIdsWithBudget();
}
