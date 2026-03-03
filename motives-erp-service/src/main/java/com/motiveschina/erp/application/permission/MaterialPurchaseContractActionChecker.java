package com.motiveschina.erp.application.permission;

import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractStatus;
import com.motiveschina.erp.framework.core.permission.AbstractActionChecker;
import com.motiveschina.erp.framework.core.permission.Allow;
import org.springframework.stereotype.Component;


@Component
public class MaterialPurchaseContractActionChecker extends AbstractActionChecker<MaterialPurchaseContract, MaterialPurchaseContractAction> {

    @Override
    protected MaterialPurchaseContractAction doAuthorize(MaterialPurchaseContract contract) {
        MaterialPurchaseContractStatus status = contract.getStatus();
        boolean isDraftOrRevokedOrRefuse =
            status == MaterialPurchaseContractStatus.DRAFT ||
            status == MaterialPurchaseContractStatus.REVOKED ||
            status == MaterialPurchaseContractStatus.REFUSE;

        boolean isEffective =
            status == MaterialPurchaseContractStatus.EFFECTIVE;

        return new MaterialPurchaseContractAction()
            .setEdit(Allow.allowWhen(isDraftOrRevokedOrRefuse, "只有草稿、撤销或拒绝状态的合同可编辑"))
            .setSubmit(Allow.allowWhen(isDraftOrRevokedOrRefuse, "只有草稿、撤销或拒绝状态的合同可提交"))
            .setDelete(Allow.allowWhen(isDraftOrRevokedOrRefuse, "只有草稿、撤销或拒绝状态的合同可删除"))
            .setReview(Allow.allowWhen(isDraftOrRevokedOrRefuse, "只有草稿、撤销或拒绝状态的合同可审核"))
            .setRevoke(Allow.allowWhen(isEffective, "只有已生效状态的合同可撤销"))
            .setReceive(Allow.allowWhen(isEffective, "只有已生效状态的合同可收料"))
            .setRegenerateContract(Allow.allowWhen(isDraftOrRevokedOrRefuse, "只有草稿、撤销或拒绝状态的合同可重新生成"));
    }
}
