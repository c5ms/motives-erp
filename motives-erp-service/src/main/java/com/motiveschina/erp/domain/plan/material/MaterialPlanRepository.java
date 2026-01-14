package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaterialPlanRepository extends DomainRepository<MaterialPlan, Long> {

    List<MaterialPlan> findByBulkOrderIdAndBulkMaterialId(@Param("bulkOrderId") Long bulkOrderId, @Param("bulkMaterialId") Long bulkMaterialId);

    List<MaterialPlan> findByPreparationId(@Param("preparationId") Long preparationId);

    List<MaterialPlan>  findByBulkOrderId(Long id);

    List<MaterialPlan>  findByBulkMaterialId(Long id);
}
