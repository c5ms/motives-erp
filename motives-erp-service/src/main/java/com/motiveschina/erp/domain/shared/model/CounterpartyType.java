package com.motiveschina.erp.domain.shared.model;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 交易对手类型
 * <p>
 * 支持所有交易对象类型
 * </p>
 *
 * <h3>交易对手类型说明</h3>
 * <ul>
 *   <li>COMPANY：公司主体（内部流转）</li>
 *   <li>SUPPLIER：供应商（外部成本）</li>
 *   <li>FACTORY：加工厂（外部成本）</li>
 *   <li>LOGISTICS：物流公司（船务费支付对象）</li>
 *   <li>CUSTOMS：海关（税金支付对象）</li>
 *   <li>OTHER：其他第三方（检品费、其他费用）</li>
 * </ul>
 *
 * <h3>预留扩展</h3>
 * <ul>
 *   <li>预留：INSPECTION_COMPANY（检品公司）</li>
 *   <li>预留：BANK（银行）</li>
 *   <li>预留：AGENCY（代理公司）</li>
 * </ul>
 */
public enum CounterpartyType implements DomainEnum {
    COMPANY,    // 公司主体（内部流转）
    SUPPLIER,   // 供应商
    FACTORY,    // 加工厂
    CUSTOMER,   // 客户
    LOGISTICS,  // 物流公司
    CUSTOMS,    // 海关
    OTHER       // 其他第三方
}
