package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductionOrderRepository extends DomainRepository<ProductionOrder, Long> {
}
