package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface InventoryRepository extends DomainRepository<Inventory, Long> {

    List<Inventory> findAllByCtx_FactoryMaterialReceiptId(Long receiptId);
}
