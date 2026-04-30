package com.motiveschina.erp.domain.financial.payment;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRequestRepository extends DomainRepository<PaymentRequest, Long> {

    List<PaymentRequest> findByBizAndStatusAndMaterialPurchaseContract_IdOrderByIdAsc(
        PaymentRequestBiz biz, PaymentRequestStatus status, Long materialPurchaseContractId);

    List<PaymentRequest> findByBizAndStatusAndProductionContract_IdOrderByIdAsc(
        PaymentRequestBiz biz, PaymentRequestStatus status, Long productionContractId);
}
