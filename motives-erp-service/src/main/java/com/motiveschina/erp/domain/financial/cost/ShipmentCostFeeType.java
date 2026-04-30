package com.motiveschina.erp.domain.financial.cost;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 出货成本费用细类枚举
 * <p>
 * 用于标记成本账的费用细类，仅用于 SHIPPING 类型的细分
 * </p>
 *
 * <h3>费用细类说明</h3>
 * <ul>
 *   <li>FREIGHT：运费</li>
 *   <li>ORIGIN_PORT_FEE：启运港费用</li>
 *   <li>DEST_PORT_FEE：目的港费用</li>
 * </ul>
 */
public enum ShipmentCostFeeType implements DomainEnum {
    FREIGHT,           // 运费
    ORIGIN_PORT_FEE,   // 启运港费用
    DEST_PORT_FEE      // 目的港费用
}
