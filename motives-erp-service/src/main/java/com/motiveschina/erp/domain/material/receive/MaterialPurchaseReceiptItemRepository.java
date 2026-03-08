package com.motiveschina.erp.domain.material.receive;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MaterialPurchaseReceiptItemRepository extends DomainRepository<MaterialPurchaseReceiptItem, Long> {

    boolean existsByPurchaseId(Long purchaseId);

}
