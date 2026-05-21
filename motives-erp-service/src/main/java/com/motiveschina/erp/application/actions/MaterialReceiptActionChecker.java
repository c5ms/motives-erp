package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.core.model.SettlementProgress;
import com.motiveschina.erp.domain.core.model.ShipmentProgress;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.core.model.MaterialReceiveStatus;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;

@Component
public class MaterialReceiptActionChecker extends AbstractActionChecker<MaterialReceipt, MaterialReceiptAction> {

    @Override
    protected MaterialReceiptAction doAuthorize(MaterialReceipt receipt) {
        boolean isDraft = receipt.getStatus() == MaterialReceiptStatus.DRAFT;
        boolean isCanceled = receipt.getStatus() == MaterialReceiptStatus.CANCELED;
        boolean isEffective = receipt.getStatus() == MaterialReceiptStatus.EFFECTIVE;

        var action = new MaterialReceiptAction();
        action.setEdit(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可编辑"));
        action.setSubmit(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可提交"));
        action.setDelete(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可删除"));
        action.setRevoke(Allow.allowWhen(canRevoke(receipt), "只有已生效可撤销"));
        action.setReceive(Allow.allowWhen(canReceive(receipt), "只有草稿或已生效且满足收料条件可收料"));
        return action;
    }

    public boolean canReceive(MaterialReceipt receipt) {
        if (receipt.getStatus() != MaterialReceiptStatus.DRAFT
            && receipt.getStatus() != MaterialReceiptStatus.EFFECTIVE) {
            return false;
        }
        if (receipt.getReceiveStatus() == MaterialReceiveStatus.RECEIVED) {
            return false;
        }
        return true;
    }

    public boolean canRevoke(MaterialReceipt receipt) {
        if (receipt.getStatus() != MaterialReceiptStatus.EFFECTIVE) {
            return false;
        }
        if (receipt.getReceiveStatus() == MaterialReceiveStatus.RECEIVED) {
            return receipt.getSettlementProgress() != SettlementProgress.COMPLETED;
        }
        return receipt.getItems().stream().noneMatch(item ->
            item.getShipmentProgress() == ShipmentProgress.ONGOING);
    }
}
