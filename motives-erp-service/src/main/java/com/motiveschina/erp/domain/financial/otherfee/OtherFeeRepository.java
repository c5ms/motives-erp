package com.motiveschina.erp.domain.financial.otherfee;

import com.motiveschina.erp.domain.core.model.PayeeType;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OtherFeeRepository extends DomainRepository<OtherFee, Long> {

    List<OtherFee> findByCostId(Long costId);

    List<OtherFee> findByPaymentRequestId(Long paymentRequestId);

    List<OtherFee> findByIdIn(List<Long> ids);

    List<OtherFee> findByPurchaseSettlementId(Long purchaseSettlementId);

    List<OtherFee> findByProductionSettlementId(Long productionSettlementId);

    @Query("SELECT f FROM OtherFee f WHERE f.status = :status " +
           "AND (f.isPaid IS NULL OR f.isPaid = false) " +
           "AND f.paymentRequest IS NULL " +
           "AND f.payerCompany.id = :payerCompanyId " +
           "AND f.currency = :currency " +
           "AND f.payeeType = :payeeType " +
           "AND f.settlementFeeStatus = 'NOT_ASSOCIATED'")
    List<OtherFee> findAvailableForPayment(
        @Param("status") OtherFeeStatus status,
        @Param("payerCompanyId") Long payerCompanyId,
        @Param("currency") String currency,
        @Param("payeeType") PayeeType payeeType);
}

