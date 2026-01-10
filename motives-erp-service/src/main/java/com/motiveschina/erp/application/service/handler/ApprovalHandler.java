package com.motiveschina.erp.application.service.handler;
import com.motiveschina.erp.domain.approval.DingApproval;

/**
 * 钉钉审批结果处理策略接口
 * 根据 DingApprovalBasicInfo.name 选择不同实现
 */
public interface ApprovalHandler {

    /**
     * 是否支持当前审批名称
     */
    boolean support(String approvalName);

    /**
     * 处理审批结果
     */
    void approvalResult(DingApproval approval);
}
