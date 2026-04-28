package com.motiveschina.erp.domain.sys.tax;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * 税率配置 Repository。
 * <p>
 * 提供税率数据的查询和删除方法，支持日期范围查询。
 * </p>
 */
@Repository
public interface MonthlyTaxRateRepository extends DomainRepository<MonthlyTaxRate, Long> {

    /**
     * 查询指定日期和国家生效的所有税率
     * 规则：effectiveDate <= date <= expiryDate
     */
    @Query("SELECT m FROM MonthlyTaxRate m WHERE m.country = :country AND m.effectiveDate <= :date AND m.expiryDate >= :date")
    List<MonthlyTaxRate> findByCountryAndEffectiveDate(@Param("country") String country, @Param("date") java.time.LocalDate date);

    /**
     * 查询指定日期、国家和税种类型生效的税率
     */
    @Query("SELECT m FROM MonthlyTaxRate m WHERE m.country = :country AND m.taxCategory = :taxCategory AND m.effectiveDate <= :date AND m.expiryDate >= :date")
    List<MonthlyTaxRate> findByCountryAndEffectiveDateAndTaxCategory(@Param("country") String country, @Param("date") java.time.LocalDate date, @Param("taxCategory") TaxCategory taxCategory);

    /**
     * 查询指定日期、国家和税种名称的税率
     */
    @Query("SELECT m FROM MonthlyTaxRate m WHERE m.country = :country AND m.taxType = :taxType AND m.effectiveDate <= :date AND m.expiryDate >= :date")
    Optional<MonthlyTaxRate> findByCountryAndEffectiveDateAndTaxType(@Param("country") String country, @Param("date") java.time.LocalDate date, @Param("taxType") String taxType);

    /**
     * 检查指定国家和税种在某个时间段内是否存在重叠配置
     */
    @Query("SELECT m FROM MonthlyTaxRate m WHERE m.country = :country AND m.taxType = :taxType AND (:id IS NULL OR m.id != :id) AND m.effectiveDate <= :expiryDate AND m.expiryDate >= :effectiveDate")
    List<MonthlyTaxRate> findOverlappingByCountryAndTaxTypeAndDateRange(@Param("country") String country, @Param("taxType") String taxType, @Param("id") Long id, @Param("effectiveDate") java.time.LocalDate effectiveDate, @Param("expiryDate") java.time.LocalDate expiryDate);

    /**
     * 查询指定国家的所有税率配置
     */
    List<MonthlyTaxRate> findByCountry(String country);
}