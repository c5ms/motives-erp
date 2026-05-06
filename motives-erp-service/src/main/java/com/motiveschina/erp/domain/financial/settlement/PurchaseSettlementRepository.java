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
public interface PurchaseSettlementRepository extends DomainRepository<PurchaseSettlement, Long> {

    @Query("SELECT s FROM PurchaseSettlement s " +
        "INNER JOIN MaterialReceipt r ON r.purchaseSettlement.id = s.id " +
        "WHERE r.id = :receiptId")
    Optional<PurchaseSettlement> findByReceiptId(@Param("receiptId") Long receiptId);

    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM PurchaseSettlement s " +
        "JOIN s.contractFeeIds cfId WHERE cfId = :contractFeeId")
    boolean existsByContractFeeId(@Param("contractFeeId") Long contractFeeId);

    @EntityGraph(attributePaths = {"purchaseOrder.fees"})
    Optional<PurchaseSettlement> findWithContractFeesById(Long id);

    @EntityGraph(attributePaths = {"settlementFees"})
    Optional<PurchaseSettlement> findWithFeesById(Long id);

    List<PurchaseSettlement> findByPaymentRequest(PaymentRequest paymentRequest);

    List<PurchaseSettlement> findByPaymentRequestId(Long paymentRequestId);

    @Query("SELECT s FROM PurchaseSettlement s " +
        "WHERE s.status = 'EFFECTIVE' " +
        "AND (s.isPaid = false OR s.isPaid IS NULL) " +
        "AND (s.paymentRequest IS NULL) " +
        "AND s.supplier.id = :supplierId")
    List<PurchaseSettlement> findAvailableForPayment(@Param("supplierId") Long supplierId);
}
