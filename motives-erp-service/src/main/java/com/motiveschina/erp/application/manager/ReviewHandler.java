package com.motiveschina.erp.application.manager;

import com.dingtalk.api.request.OapiProcessinstanceCreateRequest;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;

import java.util.List;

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
     * 获取业务对象
     *
     * @param approval 审批实例
     * @return 业务对象
     */
    T retrieveDomain(DingApproval approval);

    /**
     * 转换为钉钉审批实例
     *
     * @param t 业务对象
     * @return 钉钉审批实例
     */
    DingApproval toDingApproval(T t);

    /**
     * 创建审批表单值
     *
     * @param t 业务对象
     * @return 表单值
     */
    List<OapiProcessinstanceCreateRequest.FormComponentValueVo> toDingForm(T t);

    /**
     * 启动审批
     * <p>
     * 职责：处理启动后的业务状态变更
     *
     * @param t 业务对象
     */
    void start(T t);

    /**
     * 终止审批
     * <p>
     * 职责：处理终止后的业务状态变更
     *
     * @param t 业务对象
     */
    void terminate(T t);

    /**
     * 拒绝审批
     * <p>
     * 职责：处理拒绝后的业务状态变更
     *
     * @param t 业务对象
     */
    void refuse(T t);

    /**
     * 同意审批
     * <p>
     * 职责：处理同意后的业务状态变更
     *
     * @param t 业务对象
     */
    void agree(T t);
}
