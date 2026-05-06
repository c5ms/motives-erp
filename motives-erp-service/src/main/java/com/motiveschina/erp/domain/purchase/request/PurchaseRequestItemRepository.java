package com.motiveschina.erp.domain.purchase.request;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PurchaseRequestItemRepository extends DomainRepository<PurchaseRequestItem, Long> {
}
