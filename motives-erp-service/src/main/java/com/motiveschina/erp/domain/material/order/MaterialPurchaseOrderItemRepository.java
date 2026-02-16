package com.motiveschina.erp.domain.material.order;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MaterialPurchaseOrderItemRepository extends DomainRepository<MaterialPurchaseOrderItem, Long> {
}
