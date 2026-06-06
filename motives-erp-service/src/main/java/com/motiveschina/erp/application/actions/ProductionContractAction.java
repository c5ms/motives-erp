package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.production.schedule.ProductionContract;
import com.motiveschina.erp.domain.production.schedule.ProductionContractStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Action;
import com.motiveschina.erp.framework.core.action.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.stereotype.Component;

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

    /**
     * 加工合同操作权限检查器
     * <p>
     * 权限规则：
     * - edit: 草稿、已驳回、已撤销可编辑
     * - submit: 草稿、已驳回、已撤销可提交审批
     * - revoke: 审批中可撤回审批，已生效可撤销合同
     * - delete: 草稿、已驳回、已撤销可删除
     * - regenerateContract: 草稿、已驳回、已撤销可重新生成
     * - invalidate: 审批中可作废
     */
    @Component
    public static class ProductionContractActionChecker extends AbstractActionChecker<ProductionContract, ProductionContractAction> {

        @Override
        protected ProductionContractAction doAuthorize(ProductionContract contract) {
            ProductionContractStatus status = contract.getStatus();

            boolean canEditOrSubmitOrDeleteOrRegenerate =
                status == ProductionContractStatus.DRAFT ||
                status == ProductionContractStatus.REFUSED ||
                status == ProductionContractStatus.REVOKED;
            boolean canRevoke =
                status == ProductionContractStatus.REVIEWING ||
                status == ProductionContractStatus.EFFECTIVE;
            boolean canInvalidate =
                status == ProductionContractStatus.REVIEWING;

            var action = new ProductionContractAction();

            action.setEdit(Allow.allowWhen(canEditOrSubmitOrDeleteOrRegenerate, "只有草稿、已驳回、已撤销可编辑"));
            action.setSubmit(Allow.allowWhen(canEditOrSubmitOrDeleteOrRegenerate, "只有草稿、已驳回、已撤销可提交审批"));
            action.setRevoke(Allow.allowWhen(canRevoke, "只有审批中或已生效可撤销"));
            action.setDelete(Allow.allowWhen(canEditOrSubmitOrDeleteOrRegenerate, "只有草稿、已驳回、已撤销可删除"));
            action.setRegenerateContract(Allow.allowWhen(canEditOrSubmitOrDeleteOrRegenerate, "只有草稿、已驳回、已撤销可重新生成"));
            action.setInvalidate(Allow.allowWhen(canInvalidate, "只有审批中可作废"));

            return action;
        }
    }
}
