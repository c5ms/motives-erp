package com.motiveschina.erp.domain.payment;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentRequestRepository extends DomainRepository<PaymentRequest, Long> {
}