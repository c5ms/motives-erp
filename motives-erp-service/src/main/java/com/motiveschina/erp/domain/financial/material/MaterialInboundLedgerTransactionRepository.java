package com.motiveschina.erp.domain.financial.material;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;

public interface MaterialInboundLedgerTransactionRepository extends DomainRepository<MaterialInboundLedgerTransaction, Long> {

    List<MaterialInboundLedgerTransaction> findByLedgerIdOrderByBusinessDateAsc(Long ledgerId);

    List<MaterialInboundLedgerTransaction> findByBulkMaterialCostId(Long bulkMaterialCostId);

    List<MaterialInboundLedgerTransaction> findByMaterialShipmentId(Long materialShipmentId);
}
