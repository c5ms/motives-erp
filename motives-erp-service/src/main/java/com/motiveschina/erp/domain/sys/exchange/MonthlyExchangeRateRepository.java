package com.motiveschina.erp.domain.sys.exchange;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MonthlyExchangeRateRepository extends DomainRepository<MonthlyExchangeRate, Long> {

    List<MonthlyExchangeRate> findByYearAndMonthOrderByCurrencyAsc(int year, int month);

    @Query("SELECT COUNT(m) > 0 FROM MonthlyExchangeRate m WHERE m.year = :year AND m.month = :month")
    boolean existsByYearAndMonth(@Param("year") int year, @Param("month") int month);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM MonthlyExchangeRate m WHERE m.year = :year AND m.month = :month")
    void deleteByYearAndMonth(@Param("year") int year, @Param("month") int month);
}
