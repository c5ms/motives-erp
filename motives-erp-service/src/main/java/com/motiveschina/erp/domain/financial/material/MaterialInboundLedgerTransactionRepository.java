package com.motiveschina.erp.domain.financial.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MaterialInboundLedgerTransactionRepository extends DomainRepository<MaterialInboundLedgerTransaction, Long> {

    List<MaterialInboundLedgerTransaction> findByLedgerIdOrderByBusinessDateAsc(Long ledgerId);

    List<MaterialInboundLedgerTransaction> findByBulkMaterialCostId(Long bulkMaterialCostId);

    List<MaterialInboundLedgerTransaction> findByMaterialShipmentId(Long materialShipmentId);

    @Query("SELECT t FROM MaterialInboundLedgerTransaction t " +
        "WHERE t.bizType = :bizType AND t.direction = :direction AND t.bulkMaterialCostId IN :costIds")
    List<MaterialInboundLedgerTransaction> findBulkShipmentOutTransactions(
        @Param("bizType") MaterialInboundBizType bizType,
        @Param("direction") MaterialLedgerDirection direction,
        @Param("costIds") List<Long> costIds
    );
}
