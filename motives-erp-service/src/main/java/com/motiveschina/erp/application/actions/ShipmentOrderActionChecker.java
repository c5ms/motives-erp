package com.motiveschina.erp.application.actions;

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
        boolean isDraft = status == ShipmentOrderStatus.DRAFT;
        boolean isPending = status == ShipmentOrderStatus.PENDING;
        boolean isDeclared = status == ShipmentOrderStatus.DECLARED;
        boolean canRevoke = isPending || isDeclared;
        boolean hasBooking = shipmentOrder.getBooking() != null;
        boolean canCreateExportOrder = isPending && shipmentOrder.getExportProgress() == ExportProgress.NONE;

        return new ShipmentOrderAction()
            .setEdit(Allow.allowWhen(isDraft, "只有草稿状态可编辑"))
            .setDelete(Allow.allowWhen(isDraft, "只有草稿状态可删除"))
            .setApplyDeclare(Allow.allowWhen(isDraft, "只有草稿状态可申请报关"))
            .setCompleteDeclare(Allow.allowWhen(isPending, "只有待报关状态可完成报关"))
            .setRevoke(Allow.allowWhen(canRevoke, "只有待报关或已报关状态可撤销"))
            .setEditEstimatedGoods(Allow.allowWhen(isDraft, "只有草稿状态可编辑预计数据"))
            .setEditActualGoods(Allow.allowWhen(isPending, "只有待报关状态可编辑实际数据"))
            .setEditStockInfo(Allow.allowWhen(isPending, "只有待报关状态可编辑库存信息"))
            .setCreateBooking(Allow.allowWhen(isPending && !hasBooking, "只有待报关状态且未关联订舱单可创建订舱委托"))
            .setCreateExportOrder(Allow.allowWhen(canCreateExportOrder, "只有待报关状态且出口进展为未出口可创建出口单"));
    }
}