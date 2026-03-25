package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SettlementRequestItemRepository extends DomainRepository<SettlementRequestItem, Long> {
}
