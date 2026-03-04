package com.motiveschina.erp.application.permission;

import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.production.schedule.ProductionContract;
import com.motiveschina.erp.domain.production.schedule.ProductionContractStatus;
import com.motiveschina.erp.framework.core.permission.AbstractActionChecker;
import com.motiveschina.erp.framework.core.permission.Allow;
import org.springframework.stereotype.Component;

@Component
public class ProductionContractActionChecker extends AbstractActionChecker<ProductionContract, ProductionContractAction> {

    @Override
    protected ProductionContractAction doAuthorize(ProductionContract contract) {
        ProductionContractStatus status = contract.getStatus();
        boolean isDraftOrRevoked =
            status == ProductionContractStatus.DRAFT ||
                status == ProductionContractStatus.REVOKED;
        boolean isEffective = status == ProductionContractStatus.EFFECTIVE;

        var action = new ProductionContractAction();

        action.setEdit(Allow.allowWhen(isDraftOrRevoked, "只有草稿或撤销状态的合同可编辑"));
        action.setSubmit(Allow.allowWhen(isDraftOrRevoked, "只有草稿或撤销状态的合同可提交"));
        action.setDelete(Allow.allowWhen(isDraftOrRevoked, "只有草稿或撤销状态的合同可删除"));
        action.setRevoke(Allow.allowWhen(isEffective, "只有已生效状态的合同可撤销"));
        action.setRegenerateContract(Allow.allowWhen(isDraftOrRevoked, "只有草稿或撤销状态的合同可重新生成"));

        return action;
    }
}
