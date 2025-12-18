package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SettlementOrderRepository extends DomainRepository<SettlementOrder, Long> {

    @Query("SELECT so FROM SettlementOrder so WHERE so.settlement.id = :settlementId ORDER BY so.createAt DESC")
    List<SettlementOrder> findBySettlementId(@Param("settlementId") Long settlementId);
}

