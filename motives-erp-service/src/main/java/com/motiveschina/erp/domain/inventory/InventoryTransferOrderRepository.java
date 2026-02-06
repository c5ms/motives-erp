package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryTransferOrderRepository extends DomainRepository<InventoryTransferOrder, Long> {
}

