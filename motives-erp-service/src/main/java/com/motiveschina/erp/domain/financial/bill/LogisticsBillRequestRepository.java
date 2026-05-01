package com.motiveschina.erp.domain.financial.bill;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LogisticsBillRequestRepository extends DomainRepository<LogisticsBillRequest, Long> {

    List<LogisticsBillRequest> findByPaymentRequestId(Long paymentRequestId);

}
