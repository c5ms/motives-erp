package com.motiveschina.erp.application.permission;

import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractStatus;
import com.motiveschina.erp.framework.core.permission.AbstractPermissionAuthorizer;
import com.motiveschina.erp.framework.core.permission.Permit;
import org.springframework.stereotype.Component;


@Component
public class MaterialPurchaseContractAuthorizer extends AbstractPermissionAuthorizer<MaterialPurchaseContract, MaterialPurchaseContractPermission> {

    @Override
    protected MaterialPurchaseContractPermission doAuthorize(MaterialPurchaseContract contract) {
        MaterialPurchaseContractStatus status = contract.getStatus();
        boolean isDraftOrRevokedOrRefuse =
            status == MaterialPurchaseContractStatus.DRAFT ||
            status == MaterialPurchaseContractStatus.REVOKED ||
            status == MaterialPurchaseContractStatus.REFUSE;

        boolean isEffective =
            status == MaterialPurchaseContractStatus.EFFECTIVE;

        return new MaterialPurchaseContractPermission()
            .setEdit(Permit.allowWhen(isDraftOrRevokedOrRefuse, "只有草稿、撤销或拒绝状态的合同可编辑"))
            .setSubmit(Permit.allowWhen(isDraftOrRevokedOrRefuse, "只有草稿、撤销或拒绝状态的合同可提交"))
            .setDelete(Permit.allowWhen(isDraftOrRevokedOrRefuse, "只有草稿、撤销或拒绝状态的合同可删除"))
            .setReview(Permit.allowWhen(isDraftOrRevokedOrRefuse, "只有草稿、撤销或拒绝状态的合同可审核"))
            .setRevoke(Permit.allowWhen(isEffective, "只有已生效状态的合同可撤销"))
            .setReceive(Permit.allowWhen(isEffective, "只有已生效状态的合同可收料"))
            .setRegenerateContract(Permit.allowWhen(isDraftOrRevokedOrRefuse, "只有草稿、撤销或拒绝状态的合同可重新生成"));
    }
}
