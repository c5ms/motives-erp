package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.bulk.vas.VasBom;
import com.motiveschina.erp.domain.bulk.vas.VasBomStatus;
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
public class VasBomAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow addItem = Allow.deny();
    private Allow removeItem = Allow.deny();
    private Allow clearSku = Allow.deny();

    @Component
    public static class VasBomActionChecker extends AbstractActionChecker<VasBom, VasBomAction> {

        @Override
        protected VasBomAction doAuthorize(VasBom vasBom) {
            VasBomStatus status = vasBom.getStatus();

            boolean isDraft = status == VasBomStatus.DRAFT;
            boolean isEffective = status == VasBomStatus.EFFECTIVE;
            boolean canEdit = isDraft || isEffective;

            return new VasBomAction()
                .setEdit(Allow.allowWhen(canEdit, "只有草稿或已生效状态可编辑"))
                .setSubmit(Allow.allowWhen(isDraft, "只有草稿状态可提交"))
                .setDelete(Allow.allowWhen(isDraft, "只有草稿状态可删除"))
                .setAddItem(Allow.allowWhen(canEdit, "只有草稿或已生效状态可添加物料"))
                .setRemoveItem(Allow.allowWhen(canEdit, "只有草稿或已生效状态可删除物料"))
                .setClearSku(Allow.allowWhen(canEdit, "只有草稿或已生效状态可清空SKU配置"));
        }
    }
}

