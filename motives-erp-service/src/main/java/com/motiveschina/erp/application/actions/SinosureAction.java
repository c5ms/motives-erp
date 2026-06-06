package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.shipment.sinosure.Sinosure;
import com.motiveschina.erp.domain.shipment.sinosure.SinosureStatus;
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
public class SinosureAction implements Action {

    private Allow edit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow effective = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow linkBulkShipments = Allow.deny();

    @Component
    public static class SinosureActionChecker extends AbstractActionChecker<Sinosure, SinosureAction> {

        @Override
        protected SinosureAction doAuthorize(Sinosure sinosure) {
            SinosureStatus status = sinosure.getStatus();
            boolean isDraft = status == SinosureStatus.DRAFT;
            boolean isEffective = status == SinosureStatus.EFFECTIVE;
            boolean canEdit = sinosure.canEdit();
            boolean canDelete = sinosure.canDelete();

            return new SinosureAction()
                .setEdit(Allow.allowWhen(canEdit, "只有草稿可编辑"))
                .setDelete(Allow.allowWhen(canDelete, "只有草稿可删除"))
                .setEffective(Allow.allowWhen(isDraft, "只有草稿可生效"))
                .setRevoke(Allow.allowWhen(isEffective, "只有已生效可撤销"))
                .setLinkBulkShipments(Allow.allowWhen(isDraft, "只有草稿可关联成衣走货计划"));
        }
    }
}
