package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 地域
 * <p>
 * 用于标记生产所在地，影响成本计算逻辑
 * </p>
 */
// todo Can we make this enum as Region directly?
public enum Region implements DomainEnum {

    /** 国内生产 */
    DOMESTIC,

    /** 海外生产 */
    OVERSEAS
}
