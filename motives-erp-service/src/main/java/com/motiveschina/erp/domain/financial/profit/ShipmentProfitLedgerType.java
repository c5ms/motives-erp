package com.motiveschina.erp.domain.financial.profit;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 出货利润账类型枚举
 * <p>
 * 用于标记利润账的利润类型
 * </p>
 *
 * <h3>利润类型说明</h3>
 * <ul>
 *   <li>MATERIAL_EXPORT：物料出口利润，国内采购物料卖给海外主体</li>
 *   <li>BULK_EXPORT：成衣出口利润（A段），国内主体卖给海外主体</li>
 *   <li>BULK_SALES：成衣销售利润（B段），海外主体卖给客户</li>
 *   <li>BULK_MARGIN：集团成衣毛利，独立计算，归属主体和交易对手为空</li>
 * </ul>
 */
public enum ShipmentProfitLedgerType implements DomainEnum {
    MATERIAL_EXPORT,  // 物料出口利润
    BULK_EXPORT,      // 成衣出口利润（A段）
    BULK_SALES,       // 成衣销售利润（B段）
    BULK_MARGIN       // 集团成衣毛利
}