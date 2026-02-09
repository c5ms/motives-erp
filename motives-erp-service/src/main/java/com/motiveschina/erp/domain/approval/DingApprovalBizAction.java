package com.motiveschina.erp.domain.approval;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum DingApprovalBizAction implements DomainEnum {
    /**
     * 基于原来的实例修改而来
     */
    MODIFY,
    /**
     * 由原来的实例撤销后重新发起
     */
    REVOKE,
    /**
     * 正常发起
     */
    NONE;
}

