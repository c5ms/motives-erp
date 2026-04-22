package com.motiveschina.erp.domain.customer;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerMarkupCoefficientRepository extends DomainRepository<CustomerMarkupCoefficient, Long> {

    @Query("SELECT c FROM CustomerMarkupCoefficient c WHERE c.customer.id = :customerId AND c.effectiveDate <= :date AND c.expiryDate >= :date")
    Optional<CustomerMarkupCoefficient> findByCustomerIdAndEffectiveDate(@Param("customerId") Long customerId, @Param("date") LocalDate date);

    @Query("SELECT c FROM CustomerMarkupCoefficient c WHERE c.customer.id = :customerId AND (:id IS NULL OR c.id != :id) AND c.effectiveDate <= :expiryDate AND c.expiryDate >= :effectiveDate")
    List<CustomerMarkupCoefficient> findOverlappingByCustomerIdAndDateRange(@Param("customerId") Long customerId, @Param("id") Long id, @Param("effectiveDate") LocalDate effectiveDate, @Param("expiryDate") LocalDate expiryDate);

    List<CustomerMarkupCoefficient> findByCustomerId(Long customerId);
}