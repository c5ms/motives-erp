package com.motiveschina.erp.domain.financial.settlement;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductionSettlementFeeAllocationRepository extends DomainRepository<ProductionSettlementFeeAllocation, Long> {

    List<ProductionSettlementFeeAllocation> findByProductionSettlement_Id(Long settlementId);

    List<ProductionSettlementFeeAllocation> findByShipment_Id(Long shipmentId);

    List<ProductionSettlementFeeAllocation> findByProductionSettlement_IdAndOtherFeeId(Long settlementId, Long otherFeeId);

    @Query("SELECT SUM(a.amount) FROM ProductionSettlementFeeAllocation a WHERE a.otherFeeId = :otherFeeId")
    BigDecimal sumAmountByOtherFeeId(@Param("otherFeeId") Long otherFeeId);

    @Modifying
    @Query("DELETE FROM ProductionSettlementFeeAllocation a WHERE a.productionSettlement.id = :settlementId AND a.otherFeeId = :otherFeeId")
    void deleteByProductionSettlement_IdAndOtherFeeId(@Param("settlementId") Long settlementId, @Param("otherFeeId") Long otherFeeId);

    @Modifying
    @Query("DELETE FROM ProductionSettlementFeeAllocation a WHERE a.productionSettlement.id = :settlementId")
    void deleteByProductionSettlement_Id(@Param("settlementId") Long settlementId);

    @Modifying
    @Query("DELETE FROM ProductionSettlementFeeAllocation a WHERE a.shipment.id = :shipmentId")
    void deleteByShipment_Id(@Param("shipmentId") Long shipmentId);
}