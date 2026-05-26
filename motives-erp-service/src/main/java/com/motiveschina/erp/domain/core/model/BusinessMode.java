package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 业务模式枚举
 * <p>
 * 用于标记出口单的业务场景，统一表达交易链条
 * </p>
 *
 */
@Deprecated
public enum BusinessMode implements DomainEnum {

    // ===== 物料 =====

    /**
     * 国内采购出口：国内主体采购→国外主体，产生 EXPORT 利润
     */
    DOMESTIC_PURCHASE_EXPORT,



    // ===== 成衣 =====

    /**
     * 国内走货：国内主体直接卖给客户
     */
    DOMESTIC_SHIPMENT,

    /**
     * 国外走货：国内→国外→客户
     */
    OVERSEAS_SHIPMENT,

    /**
     * 其他：国内采购本地使用、国外采购本地使用、国外采购出口等，无利润
     */
    OTHER,
}
