package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.shipment.imp.ImportOrder;
import com.motiveschina.erp.domain.shipment.imp.ImportOrderStatus;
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
public class ImportOrderAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow complete = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow addMaterialImport = Allow.deny();
    private Allow editMaterialImport = Allow.deny();
    private Allow deleteMaterialImport = Allow.deny();
    private Allow addMaterialBonded = Allow.deny();
    private Allow editMaterialBonded = Allow.deny();
    private Allow deleteMaterialBonded = Allow.deny();
    private Allow adjustEntryAmount = Allow.deny();
    private Allow generateReceipts = Allow.deny();

    @Component
    public static class ImportOrderActionChecker extends AbstractActionChecker<ImportOrder, ImportOrderAction> {

        @Override
        protected ImportOrderAction doAuthorize(ImportOrder importOrder) {
            ImportOrderStatus status = importOrder.getStatus();
            boolean isDraft = status == ImportOrderStatus.DRAFT;
            boolean isSubmitted = status == ImportOrderStatus.SUBMITTED;
            boolean isCompleted = status == ImportOrderStatus.COMPLETED;

            return new ImportOrderAction()
                .setEdit(Allow.allowWhen(isDraft, "只有草稿可编辑"))
                .setSubmit(Allow.allowWhen(isDraft, "只有草稿可提交"))
                .setComplete(Allow.allowWhen(isSubmitted, "只有已提交可完成"))
                .setRevoke(Allow.allowWhen(isSubmitted || isCompleted, "只有已提交或已完成可撤销"))
                .setDelete(Allow.allowWhen(importOrder.canDelete(), "只有草稿可删除"))
                .setAddMaterialImport(Allow.allowWhen(isDraft, "只有草稿可添加物料进口明细"))
                .setEditMaterialImport(Allow.allowWhen(isDraft, "只有草稿可编辑物料进口明细"))
                .setDeleteMaterialImport(Allow.allowWhen(isDraft, "只有草稿可删除物料进口明细"))
                .setAddMaterialBonded(Allow.allowWhen(isSubmitted, "只有已提交可添加保税物料"))
                .setEditMaterialBonded(Allow.allowWhen(isSubmitted, "只有已提交可编辑保税物料"))
                .setDeleteMaterialBonded(Allow.allowWhen(isSubmitted, "只有已提交可删除保税物料"))
                .setAdjustEntryAmount(Allow.allowWhen(isSubmitted, "只有已提交可调整申报总价"))
                .setGenerateReceipts(Allow.allowWhen(isSubmitted || isCompleted, "只有已提交或已完成可生成收料单"));
        }
    }
}
