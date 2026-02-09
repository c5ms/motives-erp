package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SettlementRequestOrderFeeDetailRepository extends DomainRepository<SettlementRequestOrderFeeDetail, Long> {

    List<SettlementRequestOrderFeeDetail> findBySettlementOrderId(Long settlementOrderId);
}
