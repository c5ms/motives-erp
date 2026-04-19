package com.motiveschina.erp.application.manager;

import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;

/**
 * 审批流程回调处理器接口
 * <p>
 * 设计说明：
 * - supports(domain): 判断能否处理领域实体的审批发起
 * - supports(approval): 判断能否处理审批结果回调
 * - 语义对称，Handler 负责判断，Manager 负责调用
 * <p>
 * 实现要求：
 * - 每个 Handler 只处理一种业务类型
 * - 泛型 T 必须是具体的业务实体类
 * - onApprovalResult 中需自行从 approval.getBasicInfo().getId() 加载业务对象
 */
public interface ReviewHandler<T extends AbstractDomainRoot> {

    /**
     * 判断能否处理该领域实体的审批发起
     *
     * @param domain 业务对象
     * @return true 表示该 Handler 能处理此对象的审批发起
     */
    boolean supports(AbstractDomainRoot domain);

    /**
     * 判断能否处理该审批结果回调
     *
     * @param approval 审批实例
     * @return true 表示该 Handler 能处理此审批的回调
     */
    boolean supports(DingApproval approval);

    /**
     * 发起审批流程
     *
     * @param domain 业务对象（泛型约束，编译时类型安全）
     * @return 审批实例（若发起成功）
     */
    DingApproval startReview(T domain);

    /**
     * 处理审批结果回调
     * <p>
     * 实现要求：
     * - 从 approval.getBasicInfo().getId() 加载业务对象
     * - 根据 approval.getStatus() 和 approval.getResult() 处理业务逻辑
     *
     * @param approval 审批实例（包含审批状态、结果、业务ID）
     */
    void handleResult(DingApproval approval);

    /**
     * 撤回审批
     * <p>
     * 职责：处理撤回后的业务状态变更
     * 实现要求：
     * - 判断实体状态是否允许撤回
     * - 执行业务状态流转
     * - 持久化实体
     *
     * @param domain   业务对象
     * @param approval 审批实例
     */
    void revokeReview(T domain, DingApproval approval);
}
