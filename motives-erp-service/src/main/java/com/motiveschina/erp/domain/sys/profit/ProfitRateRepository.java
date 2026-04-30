package com.motiveschina.erp.domain.sys.profit;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProfitRateRepository extends DomainRepository<ProfitRate, Long> {

    @Query("SELECT p FROM ProfitRate p WHERE p.customer.id = :customerId AND p.bizType = :bizType AND p.effectiveDate <= :date AND p.expiryDate >= :date")
    Optional<ProfitRate> findByCustomerIdAndEffectiveDateAndBizType(@Param("customerId") Long customerId, @Param("date") LocalDate date, @Param("bizType") ProfitRateBizType bizType);

    @Query("SELECT p FROM ProfitRate p WHERE p.customer.id = :customerId AND p.bizType = :bizType AND (:id IS NULL OR p.id != :id) AND p.effectiveDate <= :expiryDate AND p.expiryDate >= :effectiveDate")
    List<ProfitRate> findOverlappingByCustomerIdAndBizTypeAndDateRange(@Param("customerId") Long customerId, @Param("bizType") ProfitRateBizType bizType, @Param("id") Long id, @Param("effectiveDate") LocalDate effectiveDate, @Param("expiryDate") LocalDate expiryDate);

    List<ProfitRate> findByCustomerId(Long customerId);

    List<ProfitRate> findByCustomerIdAndBizType(Long customerId, ProfitRateBizType bizType);
}
