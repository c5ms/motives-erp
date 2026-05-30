package com.motiveschina.erp.domain.sys.tariff;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 关税税率配置 Repository。
 * <p>
 * 提供关税税率数据的查询方法，支持动态查询和时间段重叠校验。
 * </p>
 */
@Repository
public interface TariffRateRepository extends DomainRepository<TariffRate, Long> {

    /**
     * 查询指定日期和国家生效的所有关税税率配置
     * 规则：effectiveDate <= date <= expiryDate
     */
    @Query("SELECT m FROM TariffRate m WHERE m.country = :country AND m.effectiveDate <= :date AND m.expiryDate >= :date")
    List<TariffRate> findByCountryAndEffectiveDate(@Param("country") String country, @Param("date") LocalDate date);

    /**
     * 检查时间段重叠
     * 规则：同一国家、同一税种时间段不可重叠
     * 公式：重叠判断 = (effectiveDate <= existing.expiryDate) AND (expiryDate >= existing.effectiveDate)
     */
    @Query("SELECT t FROM TariffRate t WHERE t.country = :country AND t.taxType = :taxType AND (:id IS NULL OR t.id != :id) AND t.effectiveDate <= :expiryDate AND t.expiryDate >= :effectiveDate")
    List<TariffRate> findOverlappingByCountryAndTaxTypeAndDateRange(@Param("country") String country, @Param("taxType") String taxType, @Param("id") Long id, @Param("effectiveDate") LocalDate effectiveDate, @Param("expiryDate") LocalDate expiryDate);
}
