package com.motiveschina.erp.domain.financial.payment;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRequestLogisticsDeptRepository extends DomainRepository<PaymentRequestLogisticsDept, Long> {

    List<PaymentRequestLogisticsDept> findByPaymentRequestId(Long paymentRequestId);

    void deleteByPaymentRequestId(Long paymentRequestId);
}
