package com.motiveschina.erp.domain.sys.tax;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 税率提供者接口。
 * <p>
 * 提供按国家和日期查询税率的方法，用于出运阶段税金计算。
 * </p>
 */
public interface TaxRateProvider {

    /**
     * 查询指定国家和日期的所有税率
     * 
     * @param date 日期（用于查询生效的税率配置）
     * @param country 国家编码（如 USA、CHN）
     * @return 税率列表
     */
    List<TaxRate> findAll(LocalDate date, String country);

    /**
     * 查询指定国家和日期的总税率
     * 
     * @param date 日期
     * @param country 国家编码
     * @return 总税率（基础税率 + Σ附加税率）
     */
    Optional<BigDecimal> findTotalRate(LocalDate date, String country);

    /**
     * 查询指定国家和日期的基础税率
     * 
     * @param date 日期
     * @param country 国家编码
     * @return 基础税率
     */
    Optional<TaxRate> findBaseRate(LocalDate date, String country);

    /**
     * 查询指定国家和日期的附加税率
     * 
     * @param date 日期
     * @param country 国家编码
     * @return 附加税率列表
     */
    List<TaxRate> findAdditionalRates(LocalDate date, String country);
}