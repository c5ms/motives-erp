package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.domain.core.model.ExportProgress;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderStatus;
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
public class ShipmentOrderAction implements Action {

    private Allow edit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow complete = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow editGoods = Allow.deny();
    private Allow editFees = Allow.deny();
    private Allow editBulks = Allow.deny();
    private Allow createBooking = Allow.deny();
    private Allow createExportOrder = Allow.deny();
    private Allow createReceipt = Allow.deny();

    @Component
    public static class ShipmentOrderActionChecker extends AbstractActionChecker<ShipmentOrder, ShipmentOrderAction> {

        @Override
        protected ShipmentOrderAction doAuthorize(ShipmentOrder shipmentOrder) {
            ShipmentOrderStatus status = shipmentOrder.getStatus();
            boolean isProcessing = status == ShipmentOrderStatus.PROCESSING;
            boolean isCompleted = status == ShipmentOrderStatus.COMPLETED;
            boolean canRevoke = isCompleted;
            boolean canDelete = shipmentOrder.canDelete();
            boolean hasBooking = shipmentOrder.getBooking() != null;
            boolean canCreateExportOrder = isProcessing && shipmentOrder.getExportProgress() == ExportProgress.NONE;
            boolean canEditGoods = shipmentOrder.canEditGoods();
            boolean isBulk = shipmentOrder.getGoodType() == GoodType.BULK;
            boolean canEditBulks = isProcessing && isBulk;
            boolean canCreateReceipt = (isProcessing || isCompleted)
                && shipmentOrder.getBusinessMode() == BusinessMode.MATERIAL_EXPORT_FOR_PRODUCTION;

            return new ShipmentOrderAction()
                .setEdit(Allow.allowWhen(isProcessing, "只有出货中可编辑"))
                .setDelete(Allow.allowWhen(canDelete, "已完成或已关联出口单/订舱单不可删除"))
                .setComplete(Allow.allowWhen(isProcessing, "只有出货中可完成"))
                .setRevoke(Allow.allowWhen(canRevoke, "只有已完成可撤销"))
                .setEditGoods(Allow.allowWhen(canEditGoods, "只有出货中且订舱未完成可编辑货物明细"))
                .setEditFees(Allow.allowWhen(isProcessing, "只有出货中可编辑费用"))
                .setEditBulks(Allow.allowWhen(canEditBulks, "只有出货中的大货类型出货单可编辑走货计划"))
                .setCreateBooking(Allow.allowWhen(isProcessing && !hasBooking, "只有出货中且未关联订舱单可创建订舱委托"))
                .setCreateExportOrder(Allow.allowWhen(canCreateExportOrder, "只有出货中且未报关可创建出口单"))
                .setCreateReceipt(Allow.allowWhen(canCreateReceipt, "仅生产用料出口模式可生成收料单"));
        }
    }
}
