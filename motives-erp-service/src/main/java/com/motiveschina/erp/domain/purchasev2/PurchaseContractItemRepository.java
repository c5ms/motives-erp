package com.motiveschina.erp.domain.purchasev2;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PurchaseContractItemRepository extends DomainRepository<PurchaseContractItem, Long> {
}

