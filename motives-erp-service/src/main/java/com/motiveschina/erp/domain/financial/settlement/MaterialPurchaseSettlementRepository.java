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
public interface MaterialPurchaseSettlementRepository extends DomainRepository<MaterialPurchaseSettlement, Long> {

    @Query("SELECT s FROM MaterialPurchaseSettlement s " +
        "INNER JOIN MaterialPurchaseReceipt r ON r.settlement.id = s.id " +
        "WHERE r.id = :receiptId")
    Optional<MaterialPurchaseSettlement> findByReceiptId(@Param("receiptId") Long receiptId);

    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM MaterialPurchaseSettlement s " +
        "JOIN s.contractFeeIds cfId WHERE cfId = :contractFeeId")
    boolean existsByContractFeeId(@Param("contractFeeId") Long contractFeeId);

    @EntityGraph(attributePaths = {"contract.fees"})
    Optional<MaterialPurchaseSettlement> findWithContractFeesById(Long id);

    @EntityGraph(attributePaths = {"settlementFees"})
    Optional<MaterialPurchaseSettlement> findWithFeesById(Long id);

    List<MaterialPurchaseSettlement> findByPaymentRequest(PaymentRequest paymentRequest);

    List<MaterialPurchaseSettlement> findByPaymentRequestId(Long paymentRequestId);

    @Query("SELECT s FROM MaterialPurchaseSettlement s " +
        "WHERE s.status = 'EFFECTIVE' " +
        "AND (s.isPaid = false OR s.isPaid IS NULL) " +
        "AND (s.paymentRequest IS NULL) " +
        "AND s.supplier.id = :supplierId")
    List<MaterialPurchaseSettlement> findAvailableForPayment(@Param("supplierId") Long supplierId);
}
