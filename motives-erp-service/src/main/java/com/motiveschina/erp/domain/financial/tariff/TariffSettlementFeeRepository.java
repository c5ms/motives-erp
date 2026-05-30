package com.motiveschina.erp.domain.financial.tariff;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TariffSettlementFeeRepository extends DomainRepository<TariffSettlementFee, Long> {

    List<TariffSettlementFee> findByTariffSettlement_Id(Long settlementId);

    void deleteByTariffSettlement_Id(Long settlementId);

    void deleteByShipment_Id(Long shipmentId);

    List<TariffSettlementFee> findByTariffSettlement_IdAndShipment_Id(Long settlementId, Long shipmentId);
}