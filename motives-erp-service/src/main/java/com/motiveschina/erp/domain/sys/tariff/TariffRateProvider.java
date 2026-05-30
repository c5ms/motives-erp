package com.motiveschina.erp.domain.sys.tariff;

import java.time.LocalDate;

/**
 * 税率提供者接口。
 * <p>
 * 提供按国家和日期查询税率的方法，用于出运阶段税金计算。
 * </p>
 */
public interface TariffRateProvider {

    /**
     * 查询指定国家和日期的所有关税税率
     *
     * @param date    日期（用于查询生效的税率配置）
     * @param country 国家编码（如 USA、CHN）
     * @return 关税税率列表
     */
    TariffRateList get(LocalDate date, String country);
}
