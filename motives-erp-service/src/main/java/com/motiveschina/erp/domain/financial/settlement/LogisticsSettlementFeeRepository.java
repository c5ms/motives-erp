package com.motiveschina.erp.domain.financial.settlement;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LogisticsSettlementFeeRepository extends DomainRepository<LogisticsSettlementFee, Long> {

    List<LogisticsSettlementFee> findBySettlement_Id(Long settlementId);

    @Modifying
    @Query("DELETE FROM LogisticsSettlementFee f WHERE f.settlement.id = :settlementId AND f.id = :id")
    void deleteBySettlement_IdAndId(@Param("settlementId") Long settlementId, @Param("id") Long id);

    boolean existsByShipmentFee_Id(Long shipmentFeeId);

    @Query("select distinct f.shipmentFee.id from LogisticsSettlementFee f where f.shipmentFee is not null")
    List<Long> findAllLinkedShipmentFeeIds();
}
