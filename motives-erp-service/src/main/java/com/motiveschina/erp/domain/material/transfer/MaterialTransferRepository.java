package com.motiveschina.erp.domain.material.transfer;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaterialTransferRepository extends DomainRepository<MaterialTransfer, Long> {

    List<MaterialTransfer> findByRequestId(Long planId);

    long countByBulkMaterialId(Long bulkMaterialId);

    List<MaterialTransfer> findAllByInventoryTransferOrderId(Long inventoryTransferOrderId);

}
