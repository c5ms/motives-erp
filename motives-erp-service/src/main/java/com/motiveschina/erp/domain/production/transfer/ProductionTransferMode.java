package com.motiveschina.erp.domain.production.transfer;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 调厂模式：全部 / 部分
 */
public enum ProductionTransferMode implements DomainEnum {

    /** 全部 */
    FULL,

    /** 部分 */
    PARTIAL,
}
