package com.motiveschina.erp.domain.financial.payment;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PaymentRequestAdvanceOffsetRepository extends DomainRepository<PaymentRequestAdvanceOffset, Long> {

    List<PaymentRequestAdvanceOffset> findBySettlementPaymentRequestIdOrderById(Long settlementPaymentRequestId);

    @Query("SELECT COALESCE(SUM(o.amount), 0) FROM PaymentRequestAdvanceOffset o WHERE o.advancePaymentRequest.id = :aid")
    BigDecimal sumAmountByAdvancePaymentRequestId(@Param("aid") Long advancePaymentRequestId);

    @Query("SELECT COALESCE(SUM(o.amount), 0) FROM PaymentRequestAdvanceOffset o WHERE o.advancePaymentRequest.id = :aid "
        + "AND o.settlementPaymentRequest.id = :sid")
    BigDecimal sumAmountByAdvancePaymentRequestIdAndSettlementPaymentRequestId(@Param("aid") Long advancePaymentRequestId,
                                                                               @Param("sid") Long settlementPaymentRequestId);

    @Modifying
    @Query("DELETE FROM PaymentRequestAdvanceOffset o WHERE o.settlementPaymentRequest.id = :sid")
    void deleteBySettlementPaymentRequestId(@Param("sid") Long settlementPaymentRequestId);

    @Query("SELECT DISTINCT o.advancePaymentRequest.id FROM PaymentRequestAdvanceOffset o WHERE o.settlementPaymentRequest.id = :sid")
    List<Long> findAdvancePaymentRequestIdsBySettlementPaymentRequestId(@Param("sid") Long settlementPaymentRequestId);

    /** 仅查 ID，避免加载实体后 bulk DELETE 导致会话中残留托管抵扣行引发 flush 异常 */
    @Query("SELECT DISTINCT o.advancePaymentRequest.id FROM PaymentRequestAdvanceOffset o WHERE o.settlementPaymentRequest.id = :sid AND "
        + "( (o.advancePaymentRequest.materialPurchaseContract IS NOT NULL AND o.advancePaymentRequest.materialPurchaseContract.id = :cid) "
        + "OR (o.advancePaymentRequest.productionContract IS NOT NULL AND o.advancePaymentRequest.productionContract.id = :cid) )")
    List<Long> findAdvancePaymentRequestIdsBySettlementPaymentRequestIdAndContractId(@Param("sid") Long settlementPaymentRequestId,
                                                                                      @Param("cid") Long contractId);

@Modifying
    @Query("DELETE FROM PaymentRequestAdvanceOffset o WHERE o.settlementPaymentRequest.id = :sid AND "
        + "( (o.advancePaymentRequest.materialPurchaseContract IS NOT NULL AND o.advancePaymentRequest.materialPurchaseContract.id = :cid) "
        + "OR (o.advancePaymentRequest.productionContract IS NOT NULL AND o.advancePaymentRequest.productionContract.id = :cid) )")
    void deleteBySettlementPaymentRequestIdAndContractId(@Param("sid") Long settlementPaymentRequestId,
                                                          @Param("cid") Long contractId);

    List<PaymentRequestAdvanceOffset> findByAdvancePaymentRequestId(Long advancePaymentRequestId);
}
