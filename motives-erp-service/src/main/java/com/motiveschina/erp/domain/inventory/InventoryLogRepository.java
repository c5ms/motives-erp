package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;

public interface InventoryLogRepository extends DomainRepository<InventoryLog, Long> {

    List<InventoryLog> findByInventoryIdAndWay(Long id, InventoryLogWay inventoryLogWay);
}
