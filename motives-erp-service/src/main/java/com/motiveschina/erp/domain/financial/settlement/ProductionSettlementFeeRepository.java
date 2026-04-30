package com.motiveschina.erp.domain.financial.settlement;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionSettlementFeeRepository extends DomainRepository<ProductionSettlementFee, Long> {

    List<ProductionSettlementFee> findBySettlementId(Long settlementId);

    List<ProductionSettlementFee> findByShipmentId(Long shipmentId);

    void deleteBySettlementId(Long settlementId);

    void deleteByShipmentId(Long shipmentId);
}
