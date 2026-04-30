package com.motiveschina.erp.domain.financial.settlement;

import com.motiveschina.erp.domain.financial.payment.PaymentRequest;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionSettlementRepository extends DomainRepository<ProductionSettlement, Long> {

    List<ProductionSettlement> findByPaymentRequest(PaymentRequest paymentRequest);

    List<ProductionSettlement> findByPaymentRequestId(Long paymentRequestId);

    @Query("SELECT s FROM ProductionSettlement s " +
        "WHERE s.status = 'EFFECTIVE' " +
        "AND (s.isPaid = false OR s.isPaid IS NULL) " +
        "AND (s.paymentRequest IS NULL) " +
        "AND s.paymentFactory.id = :factoryId")
    List<ProductionSettlement> findAvailableForPayment(@Param("factoryId") Long factoryId);
}
