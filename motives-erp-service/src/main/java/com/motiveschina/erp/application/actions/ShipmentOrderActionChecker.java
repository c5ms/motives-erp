package com.motiveschina.erp.application.actions;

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
        boolean isEffective = status == ShipmentOrderStatus.EFFECTIVE;
        boolean isShipped = status == ShipmentOrderStatus.SHIPPED;
        boolean canRevoke = isEffective || isShipped;
        boolean hasBooking = shipmentOrder.getBooking() != null;

        return new ShipmentOrderAction()
            .setEdit(Allow.allowWhen(isDraft, "只有草稿状态可编辑"))
            .setDelete(Allow.allowWhen(isDraft, "只有草稿状态可删除"))
            .setSubmit(Allow.allowWhen(isDraft, "只有草稿状态可提交生效"))
            .setShip(Allow.allowWhen(isEffective, "只有生效状态可出运"))
            .setRevoke(Allow.allowWhen(canRevoke, "只有生效或已出运状态可撤销"))
            .setEditEstimatedGoods(Allow.allowWhen(isDraft, "只有草稿状态可编辑预计数据"))
            .setEditActualGoods(Allow.allowWhen(isEffective, "只有生效状态可编辑实际数据"))
            .setEditStockInfo(Allow.allowWhen(isEffective, "只有生效状态可编辑库存信息"))
            .setMarkShipped(Allow.allowWhen(isEffective, "只有生效状态可标记已发货"))
            .setCreateBooking(Allow.allowWhen(isEffective && !hasBooking, "只有生效状态且未关联订舱单可创建订舱委托"));
    }
}
