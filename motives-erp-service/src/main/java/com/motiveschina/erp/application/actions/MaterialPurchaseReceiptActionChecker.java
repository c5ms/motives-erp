package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;

@Component
public class MaterialPurchaseReceiptActionChecker extends AbstractActionChecker<MaterialPurchaseReceipt, MaterialPurchaseReceiptAction> {

    @Override
    protected MaterialPurchaseReceiptAction doAuthorize(MaterialPurchaseReceipt receipt) {
        boolean isDraft = receipt.getStatus() == MaterialPurchaseReceiptStatus.DRAFT;
        boolean isCanceled = receipt.getStatus() == MaterialPurchaseReceiptStatus.CANCELED;
        boolean isEffective = receipt.getStatus() == MaterialPurchaseReceiptStatus.EFFECTIVE;

        var action = new MaterialPurchaseReceiptAction();
        action.setEdit(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可编辑"));
        action.setSubmit(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可提交"));
        action.setDelete(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可删除"));
        action.setRevoke(Allow.allowWhen(isEffective, "只有已生效可撤销"));
        return action;
    }
}