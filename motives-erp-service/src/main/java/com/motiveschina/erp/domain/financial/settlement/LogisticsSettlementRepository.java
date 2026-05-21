package com.motiveschina.erp.domain.financial.settlement;

import com.motiveschina.erp.domain.financial.payment.PaymentRequest;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LogisticsSettlementRepository extends DomainRepository<LogisticsSettlement, Long> {

    @EntityGraph(attributePaths = {"settlementFees"})
    Optional<LogisticsSettlement> findWithFeesById(Long id);

    @Query("SELECT DISTINCT s FROM LogisticsSettlement s " +
        "LEFT JOIN FETCH s.logisticsAcceptance db " +
        "LEFT JOIN FETCH db.buyer " +
        "LEFT JOIN FETCH db.sellers " +
        "LEFT JOIN FETCH s.payer " +
        "LEFT JOIN FETCH s.payee " +
        "LEFT JOIN FETCH s.settlementFees sf " +
        "LEFT JOIN FETCH sf.logisticsFee " +
        "WHERE s.id = :id")
    Optional<LogisticsSettlement> findDetailById(@Param("id") Long id);

    List<LogisticsSettlement> findByPaymentRequest(PaymentRequest paymentRequest);

    List<LogisticsSettlement> findByPaymentRequestId(Long paymentRequestId);

    @Query("SELECT s FROM LogisticsSettlement s " +
        "WHERE s.status = 'EFFECTIVE' " +
        "AND (s.isPaid = false OR s.isPaid IS NULL) " +
        "AND (s.paymentRequest IS NULL) " +
        "AND s.payee.id = :forwarderId " +
        "AND s.currency = :currency")
    List<LogisticsSettlement> findAvailableForPayment(
        @Param("forwarderId") Long forwarderId,
        @Param("currency") String currency);
}
