package com.motiveschina.erp.domain.financial.settlement;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionSettlementFeeRepository extends DomainRepository<ProductionSettlementFee, Long> {

    List<ProductionSettlementFee> findByProductionSettlement_Id(Long settlementId);

    List<ProductionSettlementFee> findByShipment_Id(Long shipmentId);

    @Modifying
    @Query("DELETE FROM ProductionSettlementFee f WHERE f.productionSettlement.id = :settlementId")
    void deleteByProductionSettlement_Id(@Param("settlementId") Long settlementId);

    @Modifying
    @Query("DELETE FROM ProductionSettlementFee f WHERE f.shipment.id = :shipmentId")
    void deleteByShipment_Id(@Param("shipmentId") Long shipmentId);
}
