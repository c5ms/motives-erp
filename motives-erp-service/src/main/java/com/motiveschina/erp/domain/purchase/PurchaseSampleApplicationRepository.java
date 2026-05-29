package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PurchaseSampleApplicationRepository extends DomainRepository<PurchaseSampleApplication, Long> {

    Optional<PurchaseSampleApplication> findByNo(OrderNo no);

    @Query("SELECT a FROM PurchaseSampleApplication a LEFT JOIN FETCH a.details WHERE a.id = :id")
    Optional<PurchaseSampleApplication> findByIdWithDetails(Long id);

    @Query("SELECT a FROM PurchaseSampleApplication a WHERE a.status = :status AND a.paymentRequestId IS NULL")
    java.util.List<PurchaseSampleApplication> findByStatusAndPaymentRequestIdNull(PurchaseSampleApplicationStatus status);

    @Query("SELECT a FROM PurchaseSampleApplication a LEFT JOIN FETCH a.details WHERE a.paymentRequestId = :paymentRequestId")
    java.util.List<PurchaseSampleApplication> findByPaymentRequestId(@Param("paymentRequestId") Long paymentRequestId);

    @Query("SELECT a FROM PurchaseSampleApplication a WHERE a.supplier.id = :supplierId AND a.currency = :currency AND a.status = :status AND a.paymentRequestId IS NULL")
    java.util.List<PurchaseSampleApplication> findBySupplierIdAndCurrencyAndStatusAndPaymentRequestIdNull(
        Long supplierId, String currency, PurchaseSampleApplicationStatus status);
}