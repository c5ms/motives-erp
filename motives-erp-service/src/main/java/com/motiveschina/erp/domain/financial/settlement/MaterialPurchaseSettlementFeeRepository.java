package com.motiveschina.erp.domain.financial.settlement;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialPurchaseSettlementFeeRepository extends DomainRepository<MaterialPurchaseSettlementFee, Long> {

    List<MaterialPurchaseSettlementFee> findBySettlementId(Long settlementId);

    void deleteBySettlementIdAndId(Long settlementId, Long id);

    void deleteByItemId(Long itemId);
}
