package com.motiveschina.erp.domain.production.plan;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductionPlanRepository extends DomainRepository<ProductionPlan, Long> {

    Optional<ProductionPlan> findByBulkOrderId(@Param("bulkOrderId") Long bulkOrderId);

}
