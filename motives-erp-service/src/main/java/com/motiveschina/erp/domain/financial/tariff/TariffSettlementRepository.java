package com.motiveschina.erp.domain.financial.tariff;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TariffSettlementRepository extends DomainRepository<TariffSettlement, Long> {

    List<TariffSettlement> findByCustomer_Id(Long customerId);

    int countByStatus(TariffSettlementStatus status);

    List<TariffSettlement> findByPaymentRequest_Id(Long paymentRequestId);

    List<TariffSettlement> findByPayee_IdAndCurrencyAndStatusAndPaymentRequestNull(Long payeeId, String currency, TariffSettlementStatus status);
    
    default List<TariffSettlement> findAvailableForPayment(Long forwarderId, String currency) {
        return findByPayee_IdAndCurrencyAndStatusAndPaymentRequestNull(forwarderId, currency, TariffSettlementStatus.EFFECTIVE);
    }
}