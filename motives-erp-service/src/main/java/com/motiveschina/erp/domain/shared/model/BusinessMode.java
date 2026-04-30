package com.motiveschina.erp.domain.shared.model;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 业务模式枚举
 * <p>
 * 用于标记出运委托的业务场景，统一表达交易链条
 * </p>
 *
 * <h3>物料场景</h3>
 * <ul>
 *   <li>DOMESTIC_PURCHASE_EXPORT：国内采购出口，国内主体采购→国外主体，产生 EXPORT 利润</li>
 *   <li>OTHER：其他场景（国内采购本地使用、国外采购本地使用等），无利润</li>
 * </ul>
 *
 * <h3>成衣场景</h3>
 * <ul>
 *   <li>DOMESTIC_SHIPMENT：国内走货，国内主体直接卖给客户</li> shuxi
 *   <li>OVERSEAS_SHIPMENT：国外走货，国内→国外→客户</li>
 * </ul>
 *
 * <h3>扩展策略</h3>
 * <p>
 * 未来如有新业务场景需要精确标记，从 OTHER 中细分并新增枚举值。
 * </p>
 */
public enum BusinessMode implements DomainEnum {

    // ===== 物料 =====

    /** 国内采购出口：国内主体采购→国外主体，产生 EXPORT 利润 */
    DOMESTIC_PURCHASE_EXPORT,

    /** 其他：国内采购本地使用、国外采购本地使用、国外采购出口等，无利润 */
    OTHER,

    // ===== 成衣 =====

    /** 国内走货：国内主体直接卖给客户 */
    DOMESTIC_SHIPMENT,

    /** 国外走货：国内→国外→客户 */
    OVERSEAS_SHIPMENT
}
