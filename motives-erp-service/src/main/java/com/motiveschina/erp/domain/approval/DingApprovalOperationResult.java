package com.motiveschina.erp.domain.approval;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum DingApprovalOperationResult implements DomainEnum {
    /**
     * 同意
     */
    AGREE,
    /**
     * 拒绝
     */
    REFUSE,
    /**
     * 未处理
     */
    NONE;
}
