package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 物料对开状态
 * <p>
 * 用于标记外贸企业是否已向工厂对开物料发票
 * </p>
 */
public enum MaterialCounterpartStatus implements DomainEnum {
    NONE,      // 未对开
    PARTIAL,   // 部分对开
    FULL       // 全部对开
}