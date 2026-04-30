package com.motiveschina.erp.domain.financial.payment;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PaymentRequestSettlementOffsetRepository extends DomainRepository<PaymentRequestSettlementOffset, Long> {

    List<PaymentRequestSettlementOffset> findBySettlementPaymentRequestIdOrderById(Long settlementPaymentRequestId);

    @Query("SELECT COALESCE(SUM(o.offsetAmount), 0) FROM PaymentRequestSettlementOffset o "
        + "WHERE o.settlementPaymentRequest.id = :prId AND o.contractId = :contractId")
    BigDecimal sumOffsetAmountByPaymentRequestIdAndContractId(@Param("prId") Long paymentRequestId,
                                                              @Param("contractId") Long contractId);

    @Modifying
    @Query("DELETE FROM PaymentRequestSettlementOffset o WHERE o.settlementPaymentRequest.id = :sid")
    void deleteBySettlementPaymentRequestId(@Param("sid") Long settlementPaymentRequestId);

    @Modifying
    @Query("DELETE FROM PaymentRequestSettlementOffset o WHERE o.settlementPaymentRequest.id = :sid AND o.contractId = :cid")
    void deleteBySettlementPaymentRequestIdAndContractId(@Param("sid") Long settlementPaymentRequestId,
                                                         @Param("cid") Long contractId);
}
