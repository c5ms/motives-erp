package com.motiveschina.erp.domain.purchase.plan;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialPlanRepository extends DomainRepository<MaterialPlan, Long> {

    List<MaterialPlan> findByBulkOrderIdAndBulkMaterialId(@Param("bulkOrderId") Long bulkOrderId, @Param("bulkMaterialId") Long bulkMaterialId);

    List<MaterialPlan> findByPreparationId(@Param("preparationId") Long preparationId);

    List<MaterialPlan>  findByBulkOrderId(Long id);

    List<MaterialPlan>  findByBulkMaterialId(Long id);

    boolean existsByBulkMaterialIdAndIsCompleted(Long bulkMaterialId, boolean isCompleted);
}
