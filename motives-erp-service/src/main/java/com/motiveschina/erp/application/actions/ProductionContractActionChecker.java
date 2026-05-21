package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.production.schedule.ProductionContract;
import com.motiveschina.erp.domain.production.schedule.ProductionContractStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;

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
public class ProductionContractActionChecker extends AbstractActionChecker<ProductionContract, ProductionContractAction> {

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
