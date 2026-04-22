package com.motiveschina.erp.domain.ledger;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;

public interface MaterialLedgerTransactionRepository extends DomainRepository<MaterialLedgerTransaction, Long> {

    List<MaterialLedgerTransaction> findByLedgerIdOrderByBusinessDateAsc(Long ledgerId);
    
    List<MaterialLedgerTransaction> findByBulkMaterialCostId(Long bulkMaterialCostId);

    List<MaterialLedgerTransaction> findByMaterialShipmentId(Long materialShipmentId);
}