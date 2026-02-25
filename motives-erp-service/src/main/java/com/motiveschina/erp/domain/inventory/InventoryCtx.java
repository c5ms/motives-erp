package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.sys.partner.Customer;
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

    @Column(name = "rel_sample_receipt_id")
    private Long sampleReceiptId;

    @Column(name = "rel_sample_receipt_item_id")
    private Long sampleReceiptItemId;

    @Column(name = "rel_sample_order_id")
    private Long sampleOrderId;

    @Column(name = "rel_sample_order_receipt_id")
    private Long sampleOrderReceiptId;

    public static InventoryCtx forSampleReceipt(Long sampleReceiptId, Long sampleReceiptItemId, String styleNo, Customer customer) {
        var ctx = new InventoryCtx();
        ctx.setSource(InventorySource.SAMPLE_RECEIPT);
        ctx.setType(InventoryType.SAMPLE_GARMENT);
        ctx.setSampleReceiptId(sampleReceiptId);
        ctx.setSampleReceiptItemId(sampleReceiptItemId);
        ctx.setStyleNo(styleNo);
        ctx.setCustomer(customer);
        return ctx;
    }

    public static InventoryCtx forSampleOrderReceipt(Long sampleOrderId, Long sampleOrderReceiptId, String styleNo, Customer customer) {
        var ctx = new InventoryCtx();
        ctx.setSource(InventorySource.SAMPLE_ORDER);
        ctx.setType(InventoryType.SAMPLE_GARMENT);
        ctx.setSampleOrderId(sampleOrderId);
        ctx.setSampleOrderReceiptId(sampleOrderReceiptId);
        ctx.setStyleNo(styleNo);
        ctx.setCustomer(customer);
        return ctx;
    }

    public static InventoryCtx fromPurchase(MaterialPurchaseSchedule purchaseSchedule) {
        var ctx = new InventoryCtx();
        ctx.setSource(InventorySource.PURCHASE);
        ctx.setType(toInventoryType(purchaseSchedule.getPurpose()));
        ctx.setBulkOrderId(purchaseSchedule.getBulkOrderId());
        ctx.setPurchaseOrderId(purchaseSchedule.getPurchaseOrderId());
        ctx.setMaterialPurchaseId(purchaseSchedule.getId());
        ctx.setStyleNo(purchaseSchedule.getStyleNo());
        ctx.setCustomer(purchaseSchedule.getCustomer());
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
