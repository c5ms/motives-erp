package com.motiveschina.erp.domain.financial.settlement;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PurchaseSettlementFeeRepository extends DomainRepository<PurchaseSettlementFee, Long> {

    List<PurchaseSettlementFee> findByPurchaseSettlement_Id(Long settlementId);

    @Modifying
    @Query("DELETE FROM PurchaseSettlementFee f WHERE f.purchaseSettlement.id = :settlementId AND f.id = :id")
    void deleteByPurchaseSettlement_IdAndId(@Param("settlementId") Long settlementId, @Param("id") Long id);

    void deleteByMaterialBatch_Id(Long materialBatchId);
}
