package com.motiveschina.erp.domain.approval;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum DingApprovalOperationType implements DomainEnum {
    /**
     * 正常执行任务
     */
    EXECUTE_TASK_NORMAL,
    /**
     * 代理人执行任务
     */
    EXECUTE_TASK_AGENT,
    /**
     * 前加签任务
     */
    APPEND_TASK_BEFORE,
    /**
     * 后加签任务
     */
    APPEND_TASK_AFTER,
    /**
     * 转交任务
     */
    REDIRECT_TASK,
    /**
     * 发起流程实例
     */
    START_PROCESS_INSTANCE,
    /**
     * 终止(撤销)流程实例
     */
    TERMINATE_PROCESS_INSTANCE,
    /**
     * 结束流程实例
     */
    FINISH_PROCESS_INSTANCE,
    /**
     * 添加评论
     */
    ADD_REMARK,
    /**
     * 审批退回
     */
    REDIRECT_PROCESS,
    /**
     * 抄送
     */
    PROCESS_CC,
    /**
     * 自动执行任务
     */
    EXECUTE_TASK_AUTO
}

