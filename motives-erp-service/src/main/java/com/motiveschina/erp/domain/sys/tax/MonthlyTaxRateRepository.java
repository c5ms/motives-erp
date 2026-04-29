package com.motiveschina.erp.domain.sys.tax;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * 税率配置 Repository。
 * <p>
 * 提供税率数据的查询方法，支持日期范围查询。
 * </p>
 */
@Repository
public interface MonthlyTaxRateRepository extends DomainRepository<MonthlyTaxRate, Long> {

    /**
     * 查询指定日期和国家生效的税率配置
     * 规则：effectiveDate <= date <= expiryDate
     */
    @Query("SELECT m FROM MonthlyTaxRate m WHERE m.country = :country AND m.effectiveDate <= :date AND m.expiryDate >= :date")
    Optional<MonthlyTaxRate> findByCountryAndEffectiveDate(@Param("country") String country, @Param("date") java.time.LocalDate date);

    /**
     * 查询指定国家的所有税率配置
     */
    List<MonthlyTaxRate> findByCountry(String country);

    /**
     * 检查指定国家在某个时间段内是否存在重叠配置
     */
    @Query("SELECT m FROM MonthlyTaxRate m WHERE m.country = :country AND (:id IS NULL OR m.id != :id) AND m.effectiveDate <= :expiryDate AND m.expiryDate >= :effectiveDate")
    List<MonthlyTaxRate> findOverlappingByCountryAndDateRange(@Param("country") String country, @Param("id") Long id, @Param("effectiveDate") java.time.LocalDate effectiveDate, @Param("expiryDate") java.time.LocalDate expiryDate);
}