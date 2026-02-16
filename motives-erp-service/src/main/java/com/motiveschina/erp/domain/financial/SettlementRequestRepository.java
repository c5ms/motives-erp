package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SettlementRequestRepository extends DomainRepository<SettlementRequest, Long> {
    Optional<SettlementRequest> findByPurchaseId(Long purchaseId);

    Optional<SettlementRequest> findByProductionId(Long productionId);

    Optional<SettlementRequest> findByDeliveryId(Long deliveryId);
}
