package com.motiveschina.erp.domain.approval;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum DingApprovalTaskResult implements DomainEnum {
    /**
     * 同意
     */
    AGREE,
    /**
     * 拒绝
     */
    REFUSE,
    /**
     * 转交
     */
    REDIRECTED,
    /**
     * 待处理
     */
    NONE
}

