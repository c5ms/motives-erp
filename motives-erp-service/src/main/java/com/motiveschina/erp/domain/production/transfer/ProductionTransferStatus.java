package com.motiveschina.erp.domain.production.transfer;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 调厂申请状态
 */
public enum ProductionTransferStatus implements DomainEnum {

    DRAFT,

    EFFECTIVE,

    REVOKED,

}
