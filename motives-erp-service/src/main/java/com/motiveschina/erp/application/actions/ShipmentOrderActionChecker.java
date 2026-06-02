package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.domain.core.model.ExportProgress;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;

@Component
public class ShipmentOrderActionChecker extends AbstractActionChecker<ShipmentOrder, ShipmentOrderAction> {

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
        boolean isMaterialExportForProduction = shipmentOrder.getBusinessMode() == BusinessMode.MATERIAL_EXPORT_FOR_PRODUCTION;
        boolean canCreateReceipt = isCompleted && isMaterialExportForProduction;

        return new ShipmentOrderAction()
            .setEdit(Allow.allowWhen(isProcessing, "只有出货中可编辑"))
            .setDelete(Allow.allowWhen(canDelete, "已完成或已关联出口单/订舱单不可删除"))
            .setComplete(Allow.allowWhen(isProcessing, "只有出货中可完成"))
            .setRevoke(Allow.allowWhen(canRevoke, "只有已完成可撤销"))
            .setEditGoods(Allow.allowWhen(canEditGoods, "只有出货中且订舱未完成可编辑货物明细"))
            .setEditFees(Allow.allowWhen(isProcessing, "只有出货中可编辑费用"))
            .setCreateBooking(Allow.allowWhen(isProcessing && !hasBooking, "只有出货中且未关联订舱单可创建订舱委托"))
            .setCreateExportOrder(Allow.allowWhen(canCreateExportOrder, "只有出货中且未报关可创建出口单"))
            .setCreateReceipt(Allow.allowWhen(canCreateReceipt, "只有已完成的生产用料出口可入库"));
    }
}