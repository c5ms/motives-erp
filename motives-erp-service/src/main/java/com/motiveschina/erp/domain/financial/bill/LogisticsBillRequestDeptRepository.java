package com.motiveschina.erp.domain.financial.bill;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LogisticsBillRequestDeptRepository extends DomainRepository<LogisticsBillRequestDept, Long> {


    List<LogisticsBillRequestDept> findByPaymentRequestId(Long paymentRequestId);

    @Query("SELECT d FROM LogisticsBillRequestDept d " +
           "JOIN d.logisticsBillRequest b " +
           "WHERE d.company.id = :companyId " +
           "AND d.isPaid = false " +
           "AND d.paymentRequest IS NULL " +
           "AND (:forwarderId IS NULL OR b.forwarder.id = :forwarderId) " +
           "AND (:currency IS NULL OR b.currency = :currency)")
    List<LogisticsBillRequestDept> findByCompanyIdAndIsPaidFalseWithFilters(
        @Param("companyId") Long companyId,
        @Param("forwarderId") Long forwarderId,
        @Param("currency") String currency);
}
