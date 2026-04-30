package com.motiveschina.erp.domain.financial.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MaterialIntercompanyLedgerTransactionRepository extends DomainRepository<MaterialIntercompanyLedgerTransaction, Long> {

    List<MaterialIntercompanyLedgerTransaction> findByLedgerIdOrderByBusinessDateAsc(Long ledgerId);

    List<MaterialIntercompanyLedgerTransaction> findByMaterialShipmentId(Long materialShipmentId);

    List<MaterialIntercompanyLedgerTransaction> findByTargetCompanyId(Long targetCompanyId);

    List<MaterialIntercompanyLedgerTransaction> findByBulkMaterialCostId(Long bulkMaterialCostId);

    @Query("SELECT t FROM MaterialIntercompanyLedgerTransaction t " +
           "WHERE t.bizType = :bizType AND t.direction = :direction AND t.bulkMaterialCostId IN :costIds")
    List<MaterialIntercompanyLedgerTransaction> findBulkShipmentOutTransactions(
        @Param("bizType") MaterialIntercompanyBizType bizType,
        @Param("direction") MaterialLedgerDirection direction,
        @Param("costIds") List<Long> costIds
    );
}
