package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.production.FactoryMaterialReceiptItem;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter(AccessLevel.PROTECTED)
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryCtx {

    //来源
    @Column(name = "source")
    private InventorySource source;

    // --------------------------- 采购场景  ------------------
    //物料采购计划
    @Column(name = "rel_material_schedule_id")
    private Long materialScheduleId;

    // 工厂收料单
    @Column(name = "rel_material_receipt_id")
    private Long factoryMaterialReceiptId;

    // 工厂收料单item
    @Column(name = "rel_material_receipt_item_id")
    private Long factoryMaterialReceiptItemId;


    // ---------------------------  调拨场景  ------------------
    // 调拨场景
    @Column(name = "rel_transfer_id")
    private Long transferOrderId;



    // --------------------------- 上面是来源，下面是目的 ------------------

    //目的类型
    @Column(name = "type")
    private InventoryType type;

    // 关联大货订单
    @Column(name = "rel_bulk_order_id")
    private Long bulkOrderId;

    // 备料业务
    @Column(name = "rel_preparation_id")
    private Long preparationId;


    public static InventoryCtx bulkMaterialReceiptCtx(FactoryMaterialReceiptItem receipt) {
        var ctx = new InventoryCtx();
        ctx.setSource(InventorySource.PURCHASE);
        ctx.setType(InventoryType.BULK_MATERIAL);
        ctx.setBulkOrderId(receipt.getBulkOrderId());
        ctx.setMaterialScheduleId(receipt.getScheduleId());
        ctx.setFactoryMaterialReceiptId(receipt.getReceipt().getId());
        ctx.setFactoryMaterialReceiptItemId(receipt.getId());
        return ctx;
    }

    public static InventoryCtx forward(Long bulkOrderId) {
        var ctx = new InventoryCtx();
        ctx.setSource(InventorySource.FORWARD);
        ctx.setType(InventoryType.PRODUCTION_LEFTOVER);
        ctx.setBulkOrderId(bulkOrderId);
        //todo 考虑结转还需要复制什么过来业务ID数据？
        return ctx;
    }

}
