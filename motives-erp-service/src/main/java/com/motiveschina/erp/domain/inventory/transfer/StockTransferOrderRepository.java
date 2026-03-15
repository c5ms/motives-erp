package com.motiveschina.erp.domain.inventory.transfer;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StockTransferOrderRepository extends DomainRepository<StockTransferOrder, Long> {
}
