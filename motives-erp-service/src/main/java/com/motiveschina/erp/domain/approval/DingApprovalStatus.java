package com.motiveschina.erp.domain.approval;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum DingApprovalStatus implements DomainEnum {
    /**
     * 审批中
     */
    RUNNING,
    /**
     * 已撤销
     */
    TERMINATED,
    /**
     * 审批完成
     */
    COMPLETED;

}
