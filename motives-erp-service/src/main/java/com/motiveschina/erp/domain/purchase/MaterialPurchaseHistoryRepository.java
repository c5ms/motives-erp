package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MaterialPurchaseHistoryRepository extends DomainRepository<MaterialPurchaseHistory, Long> {
    void deleteByMaterialPurchaseOrderId(Long materialPurchaseOrderId);
}
