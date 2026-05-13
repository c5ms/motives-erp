package com.motiveschina.erp.domain.financial.settlement;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PurchaseSettlementFeeAllocationRepository extends DomainRepository<PurchaseSettlementFeeAllocation, Long> {

    List<PurchaseSettlementFeeAllocation> findByPurchaseSettlement_Id(Long settlementId);

    List<PurchaseSettlementFeeAllocation> findByMaterialBatch_Id(Long materialBatchId);

    List<PurchaseSettlementFeeAllocation> findByPurchaseSettlement_IdAndOtherFeeId(Long settlementId, Long otherFeeId);

    @Query("SELECT SUM(a.amount) FROM PurchaseSettlementFeeAllocation a WHERE a.otherFeeId = :otherFeeId")
    BigDecimal sumAmountByOtherFeeId(@Param("otherFeeId") Long otherFeeId);

    @Modifying
    @Query("DELETE FROM PurchaseSettlementFeeAllocation a WHERE a.purchaseSettlement.id = :settlementId AND a.otherFeeId = :otherFeeId")
    void deleteByPurchaseSettlement_IdAndOtherFeeId(@Param("settlementId") Long settlementId, @Param("otherFeeId") Long otherFeeId);

    @Modifying
    @Query("DELETE FROM PurchaseSettlementFeeAllocation a WHERE a.purchaseSettlement.id = :settlementId")
    void deleteByPurchaseSettlement_Id(@Param("settlementId") Long settlementId);

    @Modifying
    @Query("DELETE FROM PurchaseSettlementFeeAllocation a WHERE a.materialBatch.id = :materialBatchId")
    void deleteByMaterialBatch_Id(@Param("materialBatchId") Long materialBatchId);
}