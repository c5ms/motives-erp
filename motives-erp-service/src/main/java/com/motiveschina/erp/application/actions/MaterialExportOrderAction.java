package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.domain.shipment.logistics.MaterialExportBiz;
import com.motiveschina.erp.domain.shipment.logistics.MaterialExportOrder;
import com.motiveschina.erp.domain.shipment.logistics.MaterialExportOrderStatus;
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
public class MaterialExportOrderAction implements Action {

    private Allow edit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow complete = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow editGoods = Allow.deny();
    private Allow editMaterials = Allow.deny();
    private Allow createBooking = Allow.deny();
    private Allow createReceipt = Allow.deny();
    private Allow applyForCustoms = Allow.deny();

    @Component
    public static class MaterialExportOrderActionChecker extends AbstractActionChecker<MaterialExportOrder, MaterialExportOrderAction> {

        @Override
        protected MaterialExportOrderAction doAuthorize(MaterialExportOrder order) {
            var status = order.getStatus();
            boolean isDraft = status == MaterialExportOrderStatus.DRAFT;
            boolean isCompleted = status == MaterialExportOrderStatus.COMPLETED;
            boolean canCreateReceipt = isCompleted
                && order.getBiz() == MaterialExportBiz.MATERIAL_EXPORT_FOR_PRODUCTION;

            return new MaterialExportOrderAction()
                .setEdit(Allow.allowWhen(isDraft, "只有草稿可编辑"))
                .setDelete(Allow.allowWhen(order.canDelete(), "已完成或已关联订舱单不可删除"))
                .setComplete(Allow.allowWhen(isDraft, "只有草稿可完成"))
                .setRevoke(Allow.allowWhen(isCompleted, "只有已完成可撤销"))
                .setEditGoods(Allow.allowWhen(order.canEditGoods(), "只有草稿可编辑装箱明细"))
                .setEditMaterials(Allow.allowWhen(isDraft, "只有草稿可编辑物料出货"))
                .setCreateBooking(Allow.allowWhen(isDraft, "只有草稿可创建订舱"))
                .setCreateReceipt(Allow.allowWhen(canCreateReceipt, "仅已完成的生产用料出口可生成收料单"))
                .setApplyForCustoms(Allow.allowWhen(isCompleted, "仅已完成可申请报关"));
        }
    }
}
