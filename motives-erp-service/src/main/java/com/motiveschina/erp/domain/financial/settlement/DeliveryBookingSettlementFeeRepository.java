package com.motiveschina.erp.domain.financial.settlement;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Repository
public interface DeliveryBookingSettlementFeeRepository extends DomainRepository<DeliveryBookingSettlementFee, Long> {

    List<DeliveryBookingSettlementFee> findBySettlement_Id(Long settlementId);

    @Modifying
    @Query("DELETE FROM DeliveryBookingSettlementFee f WHERE f.settlement.id = :settlementId AND f.id = :id")
    void deleteBySettlement_IdAndId(@Param("settlementId") Long settlementId, @Param("id") Long id);

    boolean existsByDeliveryBookingFee_Id(Long deliveryBookingFeeId);

    @Query("select distinct f.deliveryBookingFee.id from DeliveryBookingSettlementFee f where f.deliveryBookingFee is not null")
    List<Long> findAllLinkedDeliveryBookingFeeIds();
}
