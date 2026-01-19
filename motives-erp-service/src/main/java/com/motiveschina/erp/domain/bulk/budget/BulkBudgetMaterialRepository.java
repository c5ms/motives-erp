package com.motiveschina.erp.domain.bulk.budget;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BulkBudgetMaterialRepository extends DomainRepository<BulkBudgetMaterial, Long> {
}

