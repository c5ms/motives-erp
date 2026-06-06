package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Action;
import com.motiveschina.erp.framework.core.action.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.stereotype.Component;

import static com.motiveschina.erp.domain.production.material.ProductionMaterialReturnStatus.*;

@Getter
@Setter
@Accessors(chain = true)
public class ProductionMaterialReturnAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow delete = Allow.deny();

    @Component
    public static class ProductionMaterialReturnActionChecker
        extends AbstractActionChecker<ProductionMaterialReturn, ProductionMaterialReturnAction> {

        @Override
        protected ProductionMaterialReturnAction doAuthorize(ProductionMaterialReturn returnDoc) {
            var isPendingOrCanceled = returnDoc.getStatus() == PENDING
                || returnDoc.getStatus() == CANCELED;
            var isCompleted = returnDoc.getStatus() == COMPLETED;

            return new ProductionMaterialReturnAction()
                .setEdit(Allow.allowWhen(isPendingOrCanceled, "只有待完成或已撤销状态可编辑"))
                .setSubmit(Allow.allowWhen(isPendingOrCanceled, "只有待完成或已撤销状态可提交"))
                .setRevoke(Allow.allowWhen(isCompleted, "只有已完成状态可撤销"))
                .setDelete(Allow.allowWhen(isPendingOrCanceled, "只有待完成或已撤销状态可删除"));
        }
    }
}
