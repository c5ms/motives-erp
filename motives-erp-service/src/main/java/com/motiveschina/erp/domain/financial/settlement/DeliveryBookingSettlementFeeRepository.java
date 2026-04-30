package com.motiveschina.erp.domain.financial.settlement;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Query;

import java.util.List;

@Repository
public interface DeliveryBookingSettlementFeeRepository extends DomainRepository<DeliveryBookingSettlementFee, Long> {

    List<DeliveryBookingSettlementFee> findBySettlementId(Long settlementId);

    void deleteBySettlementIdAndId(Long settlementId, Long id);

    boolean existsByDeliveryBookingFee_Id(Long deliveryBookingFeeId);

    @Query("select distinct f.deliveryBookingFee.id from DeliveryBookingSettlementFee f where f.deliveryBookingFee is not null")
    List<Long> findAllLinkedDeliveryBookingFeeIds();
}
