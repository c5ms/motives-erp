package com.motiveschina.erp.domain.inventory.collate;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StockCollateOrderRepository extends DomainRepository<StockCollateOrder, Long> {
}
