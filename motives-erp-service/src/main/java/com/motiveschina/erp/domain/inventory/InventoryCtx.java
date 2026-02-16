package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter(AccessLevel.PROTECTED)
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryCtx {

    // 来源
    @Column(name = "source")
    private InventorySource source;

    // 库存类型
    @Column(name = "type")
    private InventoryType type;

    // 关联客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rel_customer_id")
    private Customer customer;

    // 关联采购计划
    @Column(name = "rel_material_purchase_id")
    private Long materialPurchaseId;

    // 关联调拨单
    @Column(name = "rel_transfer_id")
    private Long transferOrderId;

    // 关联大货订单
    @Column(name = "rel_bulk_order_id")
    private Long bulkOrderId;

    // 关联采购单
    @Column(name = "rel_purchase_order_id")
    private Long purchaseOrderId;

    // 大货款号
    @Column(name = "style_no")
    private String styleNo;

    public static InventoryCtx fromPurchase(MaterialPurchase purchase) {
        var ctx = new InventoryCtx();
        ctx.setSource(InventorySource.PURCHASE);
        ctx.setType(toInventoryType(purchase.getPurpose()));
        ctx.setBulkOrderId(purchase.getBulkOrderId());
        ctx.setPurchaseOrderId(purchase.getPurchaseOrderId());
        ctx.setMaterialPurchaseId(purchase.getId());
        ctx.setStyleNo(purchase.getStyleNo());
        ctx.setCustomer(purchase.getCustomer());
        return ctx;
    }

    private static InventoryType toInventoryType(MaterialRequestPurpose purpose) {
        if (purpose == null) return InventoryType.BULK_MATERIAL;
        return switch (purpose) {
            case PREPARE_FOR_CUSTOMER, PREPARE_FOR_INTERNAL -> InventoryType.PREPARATION_MATERIAL;
            default -> InventoryType.BULK_MATERIAL;
        };
    }



    public static InventoryCtx forward(InventoryCtx ctx) {
        var newCtx = new InventoryCtx();
        newCtx.setSource(InventorySource.FORWARD);
        newCtx.setType(InventoryType.PRODUCTION_LEFTOVER);
        newCtx.setBulkOrderId(ctx.getBulkOrderId());
        newCtx.setStyleNo(ctx.getStyleNo());
        newCtx.setMaterialPurchaseId(ctx.getMaterialPurchaseId());
        newCtx.setPurchaseOrderId(ctx.getPurchaseOrderId());
        return newCtx;
    }


    public static InventoryCtx materialTransferCtx(InventoryTransferOrderItem receiptItem) {
        var ctx = new InventoryCtx();
        ctx.setSource(InventorySource.TRANSFER);
        ctx.setType(InventoryType.BULK_MATERIAL);
        ctx.setStyleNo(receiptItem.getStyleNo());
        ctx.setBulkOrderId(receiptItem.getBulkOrderId());
        ctx.setPurchaseOrderId(receiptItem.getPurchaseOrderId());
        ctx.setTransferOrderId(receiptItem.getTransfer().getId());
        return ctx;
    }

}
