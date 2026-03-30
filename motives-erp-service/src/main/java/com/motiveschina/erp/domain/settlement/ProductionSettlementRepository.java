package com.motiveschina.erp.domain.settlement;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductionSettlementRepository extends DomainRepository<ProductionSettlement, Long> {
}