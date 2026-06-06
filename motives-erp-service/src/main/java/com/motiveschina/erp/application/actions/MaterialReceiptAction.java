package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.core.model.SettlementProgress;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Action;
import com.motiveschina.erp.framework.core.action.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Accessors(chain = true)
public class MaterialReceiptAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow revoke = Allow.deny();

    @Component
    public static class MaterialReceiptActionChecker extends AbstractActionChecker<MaterialReceipt, MaterialReceiptAction> {

        @Override
        protected MaterialReceiptAction doAuthorize(MaterialReceipt receipt) {
            boolean isDraft = receipt.getStatus() == MaterialReceiptStatus.DRAFT;
            boolean isCanceled = receipt.getStatus() == MaterialReceiptStatus.CANCELED;

            var action = new MaterialReceiptAction();
            action.setEdit(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可编辑"));
            action.setSubmit(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可提交"));
            action.setDelete(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可删除"));
            action.setRevoke(Allow.allowWhen(canRevoke(receipt), "只有已生效可撤销"));
            return action;
        }

        public boolean canRevoke(MaterialReceipt receipt) {
            if (receipt.getStatus() != MaterialReceiptStatus.EFFECTIVE) {
                return false;
            }
            return receipt.getSettlementProgress() != SettlementProgress.COMPLETED;
        }
    }
}
