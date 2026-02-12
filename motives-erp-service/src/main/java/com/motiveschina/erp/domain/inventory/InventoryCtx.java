package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.production.material.ProductionMaterialReceiptItem;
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
    @Column(name = "rel_material_purchase_id")
    private Long materialPurchaseId;

    // 工厂收料单
    @Column(name = "rel_factory_material_receipt_id")
    private Long factoryMaterialReceiptId;

    // 工厂收料单item
    @Column(name = "rel_factory_material_receipt_item_id")
    private Long factoryMaterialReceiptItemId;

    // 收料单（通用）
    @Column(name = "rel_production_material_receipt_id")
    private Long productionMaterialReceiptId;

    // 收料单item（通用）
    @Column(name = "rel_production_material_receipt_item_id")
    private Long productionMaterialReceiptItemId;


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

    // 大货款号
    @Column(name = "style_no")
    private String styleNo;

    // 备料业务
    @Column(name = "rel_preparation_id")
    private Long preparationId;


    public static InventoryCtx productionMaterialReceiptCtx(ProductionMaterialReceiptItem receiptItem, String styleNo) {
        var ctx = new InventoryCtx();
        ctx.setSource(InventorySource.PURCHASE);
        ctx.setType(InventoryType.BULK_MATERIAL);
        ctx.setBulkOrderId(receiptItem.getBulkOrderId());
        ctx.setStyleNo(styleNo);
        ctx.setMaterialPurchaseId(receiptItem.getPurchaseId());
        ctx.setProductionMaterialReceiptId(receiptItem.getReceipt().getId());
        ctx.setProductionMaterialReceiptItemId(receiptItem.getId());
        return ctx;
    }

    public static InventoryCtx forward(InventoryCtx ctx) {
        var newCtx = new InventoryCtx();
        newCtx.setSource(InventorySource.FORWARD);
        newCtx.setType(InventoryType.PRODUCTION_LEFTOVER);
        newCtx.setBulkOrderId(ctx.getBulkOrderId());
        newCtx.setStyleNo(ctx.getStyleNo());
        newCtx.setMaterialPurchaseId(ctx.getProductionMaterialReceiptId());
        newCtx.setProductionMaterialReceiptId(ctx.getProductionMaterialReceiptId());
        newCtx.setProductionMaterialReceiptItemId(ctx.getProductionMaterialReceiptItemId());
        return newCtx;
    }


    public static InventoryCtx materialTransferCtx(InventoryTransferOrderItem receiptItem) {
        var ctx = new InventoryCtx();
        ctx.setSource(InventorySource.TRANSFER);
        ctx.setType(InventoryType.BULK_MATERIAL);
        ctx.setStyleNo(receiptItem.getStyleNo());
        ctx.setBulkOrderId(receiptItem.getBulkOrderId());
        ctx.setPreparationId(receiptItem.getPreparationId());
        ctx.setTransferOrderId(receiptItem.getTransfer().getId());
        return ctx;
    }

}
