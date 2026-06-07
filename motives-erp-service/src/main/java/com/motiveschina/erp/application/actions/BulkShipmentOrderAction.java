package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.core.model.ExportProgress;
import com.motiveschina.erp.domain.shipment.logistics.BulkShipmentOrder;
import com.motiveschina.erp.domain.shipment.logistics.BulkShipmentOrderStatus;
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
public class BulkShipmentOrderAction implements Action {

    private Allow edit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow complete = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow editFees = Allow.deny();
    private Allow editBulks = Allow.deny();
    private Allow createBooking = Allow.deny();
    private Allow createExportOrder = Allow.deny();
    private Allow activateBooking = Allow.deny();
    private Allow activateExport = Allow.deny();

    @Component
    public static class BulkShipmentOrderActionChecker extends AbstractActionChecker<BulkShipmentOrder, BulkShipmentOrderAction> {

        @Override
        protected BulkShipmentOrderAction doAuthorize(BulkShipmentOrder bulkShipmentOrder) {
            BulkShipmentOrderStatus status = bulkShipmentOrder.getStatus();
            boolean isProcessing = status == BulkShipmentOrderStatus.PROCESSING;
            boolean isCompleted = status == BulkShipmentOrderStatus.COMPLETED;
            boolean canRevoke = isCompleted;
            boolean canDelete = bulkShipmentOrder.canDelete();
            boolean hasBooking = bulkShipmentOrder.getBooking() != null;
            boolean canCreateExportOrder = isProcessing && bulkShipmentOrder.getExportProgress() == ExportProgress.NONE;
            boolean canEdit = bulkShipmentOrder.canEdit();

            return new BulkShipmentOrderAction()
                .setEdit(Allow.allowWhen(canEdit, "已提交出运/报关委托，不可编辑"))
                .setDelete(Allow.allowWhen(canDelete, "已完成或已关联出口单/订舱单不可删除"))
                .setComplete(Allow.allowWhen(isProcessing, "只有出货中可完成"))
                .setRevoke(Allow.allowWhen(canRevoke, "只有已完成可撤销"))
                .setEditFees(Allow.allowWhen(canEdit, "已提交出运/报关委托，不可编辑费用"))
                .setEditBulks(Allow.allowWhen(canEdit, "已提交出运/报关委托，不可编辑走货计划"))
                .setCreateBooking(Allow.allowWhen(isProcessing && !hasBooking, "只有出货中且未关联订舱单可创建订舱委托"))
                .setCreateExportOrder(Allow.allowWhen(canCreateExportOrder, "只有出货中且未报关可创建出口单"))
                .setActivateBooking(Allow.allowWhen(bulkShipmentOrder.canActivateBooking(), "只有已退单的订舱可重新激活"))
                .setActivateExport(Allow.allowWhen(bulkShipmentOrder.canActivateExport(), "只有已退单的报关可重新激活"));
        }
    }
}
