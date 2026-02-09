package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SettlementRequestOrderRepository extends DomainRepository<SettlementRequestOrder, Long> {

    @Query("SELECT so FROM SettlementRequestOrder so WHERE so.settlementRequest.id = :settlementId ORDER BY so.createAt DESC")
    List<SettlementRequestOrder> findBySettlementId(@Param("settlementId") Long settlementId);
}
