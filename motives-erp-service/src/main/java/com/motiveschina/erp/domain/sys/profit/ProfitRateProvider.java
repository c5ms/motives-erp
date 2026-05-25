package com.motiveschina.erp.domain.sys.profit;

import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.user.identity.DingDept;

import java.time.LocalDate;
import java.util.Optional;

/**
 * 利润率提供者接口
 * <p>
 * 职责：提供按客户、部门、货物类型、日期查询利润率配置的方法
 * </p>
 *
 * <h3>业务规则</h3>
 * <ul>
 *   <li>规则：查询时匹配时间段（生效日期 <= 查询日期 <= 失效日期）</li>
 *   <li>规则：部门可为空，表示适用于所有部门</li>
 * </ul>
 *
 * <h3>公式锚点</h3>
 * <ul>
 *   <li>公式：成本率 = 1 - 利润率</li>
 * </ul>
 */
public interface ProfitRateProvider {

    /**
     * 查询指定客户、部门、货物类型、日期的利润率配置
     * 场景：出运台账单价计算、报关单价计算
     * 规则：时间段匹配（生效日期 <= 查询日期 <= 失效日期）
     *
     * @param customer   客户
     * @param department 部门（可为空）
     * @param goodType   货物类型
     * @param date       查询日期
     * @return 利润率配置（Optional）
     */
    Optional<ProfitRate> find(Customer customer, DingDept department, GoodType goodType, LocalDate date);
}
