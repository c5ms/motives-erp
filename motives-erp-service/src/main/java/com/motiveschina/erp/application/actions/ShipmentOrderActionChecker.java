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

        return new ShipmentOrderAction()
            .setEdit(Allow.allowWhen(isDraft, "只有草稿状态可编辑"))
            .setDelete(Allow.allowWhen(isDraft, "只有草稿状态可删除"))
            .setEffect(Allow.allowWhen(isDraft, "只有草稿状态可生效"))
            .setShip(Allow.allowWhen(isEffective, "只有生效状态可出运"))
            .setRevoke(Allow.allowWhen(canRevoke, "只有生效或已出运状态可撤销"))
            .setEditGoods(Allow.allowWhen(isDraft, "只有草稿状态可编辑货物明细"));
    }
}
