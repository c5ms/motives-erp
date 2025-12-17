package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 加工模式
 * <p>
 * 标识加工单的加工方式，用于区分不同的加工模式。
 */
public enum ProductionMode implements DomainEnum {
    /**
     * 委外加工
     * <p>
     * 委托外部工厂进行加工。
     */
    OUTSOURCING,
    /**
     * 其他
     * <p>
     * 其他加工模式，预留类型。
     */
    OTHERS;
}
