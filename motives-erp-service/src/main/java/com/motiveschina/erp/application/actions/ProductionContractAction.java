package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.framework.core.action.Action;
import com.motiveschina.erp.framework.core.action.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 加工合同操作权限
 * <p>
 * 权限字段说明：
 * - edit: 编辑权限（草稿、已驳回、已撤销可编辑）
 * - submit: 提交审批权限（草稿、已驳回、已撤销可提交）
 * - revoke: 撤销权限（审批中可撤回审批，已生效可撤销合同）
 * - delete: 删除权限（草稿、已驳回、已撤销可删除）
 * - regenerateContract: 重新生成合同权限（草稿、已驳回、已撤销可重新生成）
 * - invalidate: 作废权限（审批中可作废）
 */
@Getter
@Setter
@Accessors(chain = true)
public class ProductionContractAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow regenerateContract = Allow.deny();
    private Allow invalidate = Allow.deny();
}
