package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SettlementOrderFeeDetailRepository extends DomainRepository<SettlementOrderFeeDetail, Long> {

    @Query("SELECT sof FROM SettlementOrderFeeDetail sof WHERE sof.settlementOrder.id = :orderId")
    List<SettlementOrderFeeDetail> findByOrderId(@Param("orderId") Long orderId);

}
