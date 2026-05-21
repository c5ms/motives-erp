package com.motiveschina.erp.domain.sys.profit;

import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProfitRateRepository extends DomainRepository<ProfitRate, Long> {

    @Query("SELECT p FROM ProfitRate p WHERE p.customer.id = :customerId AND p.goodType = :goodType AND p.effectiveDate <= :date AND p.expiryDate >= :date")
    Optional<ProfitRate> findByCustomerIdAndEffectiveDateAndGoodType(@Param("customerId") Long customerId, @Param("date") LocalDate date, @Param("goodType") GoodType goodType);

    @Query("SELECT p FROM ProfitRate p WHERE p.customer.id = :customerId AND p.goodType = :goodType AND (:id IS NULL OR p.id != :id) AND p.effectiveDate <= :expiryDate AND p.expiryDate >= :effectiveDate")
    List<ProfitRate> findOverlappingByCustomerIdAndGoodTypeAndDateRange(@Param("customerId") Long customerId, @Param("goodType") GoodType goodType, @Param("id") Long id, @Param("effectiveDate") LocalDate effectiveDate, @Param("expiryDate") LocalDate expiryDate);
}
