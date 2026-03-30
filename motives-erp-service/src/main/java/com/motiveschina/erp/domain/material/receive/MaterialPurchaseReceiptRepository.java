package com.motiveschina.erp.domain.material.receive;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaterialPurchaseReceiptRepository extends DomainRepository<MaterialPurchaseReceipt, Long> {

    List<MaterialPurchaseReceipt> findBySettlementId(Long settlementId);

    @Query("SELECT r FROM MaterialPurchaseReceipt r WHERE r.contract.id = :contractId AND r.status = 'EFFECTIVE' AND r.settlement IS NULL")
    List<MaterialPurchaseReceipt> findAvailableForSettlement(@Param("contractId") Long contractId);
}
