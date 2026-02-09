package com.motiveschina.erp.domain.approval;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum DingApprovalTaskStatus implements DomainEnum {
    /**
     * 未启动
     */
    NEW,
    /**
     * 处理中
     */
    RUNNING,
    /**
     * 暂停
     */
    PAUSED,
    /**
     * 取消
     */
    CANCELED,
    /**
     * 完成
     */
    COMPLETED,
    /**
     * 终止
     */
    TERMINATED;
}

