package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SettlementRepository extends DomainRepository<Settlement, Long> {
    Optional<Settlement> findByPurchaseId(Long purchaseId);

    Optional<Settlement> findByDeliveryId(Long deliveryId);
}

