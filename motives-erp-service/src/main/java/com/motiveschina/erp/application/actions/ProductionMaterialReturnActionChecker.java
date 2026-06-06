package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;

import static com.motiveschina.erp.domain.production.material.ProductionMaterialReturnStatus.CANCELED;
import static com.motiveschina.erp.domain.production.material.ProductionMaterialReturnStatus.COMPLETED;
import static com.motiveschina.erp.domain.production.material.ProductionMaterialReturnStatus.PENDING;

@Component
public class ProductionMaterialReturnActionChecker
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
