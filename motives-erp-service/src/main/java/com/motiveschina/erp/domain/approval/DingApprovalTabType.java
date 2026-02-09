package com.motiveschina.erp.domain.approval;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum DingApprovalTabType implements DomainEnum {
    /**
     * 全部审批
     */
    ALL,
    /**
     * 我发起的
     */
    MY_INITIATED,
    /**
     * 待处理的
     */
    PENDING,
    /**
     * 已处理的
     */
    PROCESSED,
    /**
     * 抄送我的
     */
    CC_TO_ME;
}
