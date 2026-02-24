package com.motiveschina.erp.domain.inventory;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存记录
 */
@Getter
@Setter(AccessLevel.PUBLIC)
@Entity
@Table(name = "inventory_log")
public class InventoryLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JoinColumn(name = "inventory_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private Inventory inventory;

    @Column(name = "way")
    @Enumerated(EnumType.STRING)
    private InventoryLogWay way;

    @Column(name = "operation")
    @Enumerated(EnumType.STRING)
    private InventoryLogOperation operation;

    // 操作时间
    @Column(name = "log_time")
    private LocalDateTime logTime;

    @Column(name = "change_qty")
    private BigDecimal changeQty;


    //采购计划
    @Column(name = "rel_material_purchase_id")
    private Long materialPurchaseId;
    // 采购收料
    @Column(name = "material_purchase_receipt_id")
    private Long materialPurchaseReceiptId;
    // 采购收料条目
    @Column(name = "material_purchase_receipt_item_id")
    private Long materialPurchaseReceiptItemId;
    // 采购退料
    @Column(name = "material_purchase_return_id")
    private Long materialPurchaseReturnId;
    // 采购退料条目
    @Column(name = "material_purchase_return_item_id")
    private Long materialPurchaseReturnItemId;

    // 排产
    @Column(name = "production_schedule_id")
    private Long productionScheduleId;
    // 生产核料
    @Column(name = "production_material_return_id")
    private Long productionMaterialReturnId;
    // 生产核料条目
    @Column(name = "production_material_return_item_id")
    private Long productionMaterialReturnItemId;


    //采购调拨计划ID
    @Column(name = "material_transfer_id")
    private Long materialTransferId;

    //调拨单ID
    @Column(name = "inventory_transfer_order_id")
    private Long inventoryTransferOrderId;
    //调拨单item
    @Column(name = "inventory_transfer_order_item_id")
    private Long inventoryTransferOrderItemId;

    //盘点单ID
    @Column(name = "inventory_collate_order_id")
    private Long inventoryCollateOrderId;
    //盘点单item
    @Column(name = "inventory_collate_order_item_id")
    private Long inventoryCollateOrderItemId;
    @Column(name = "sample_receipt_id")
    private Long sampleReceiptId;
    @Column(name = "sample_receipt_item_id")
    private Long sampleReceiptItemId;

    @Column(name = "sample_order_id")
    private Long sampleOrderId;
    @Column(name = "sample_order_receipt_id")
    private Long sampleOrderReceiptId;

    @Column(name = "sample_order_delivery_id")
    private Long sampleOrderDeliveryId;

    @Column(name = "sample_usage_id")
    private Long sampleUsageId;
    @Column(name = "sample_usage_item_id")
    private Long sampleUsageItemId;

    //todo 应该存操作人


    public static InventoryLog create(Inventory inventory, InventoryLogWay way, InventoryLogOperation operation, BigDecimal changeQty, InventoryLog ctxLog) {
        return create(inventory, way, operation, changeQty, ctxLog, null);
    }

    public static InventoryLog create(Inventory inventory, InventoryLogWay way, InventoryLogOperation operation, BigDecimal changeQty, InventoryLog ctxLog, LocalDateTime logTime) {
        var log = new InventoryLog();
        log.inventory = inventory;
        log.way = way;
        log.operation = operation;
        if (way == InventoryLogWay.OUT) {
            log.changeQty = changeQty.abs().negate();
        } else {
            log.changeQty = changeQty.abs();
        }
        log.logTime = logTime != null ? logTime : LocalDateTime.now();
        if (ctxLog != null) {
            log.materialPurchaseId = ctxLog.materialPurchaseId;
            log.materialPurchaseReceiptId = ctxLog.materialPurchaseReceiptId;
            log.materialPurchaseReceiptItemId = ctxLog.materialPurchaseReceiptItemId;
            log.productionScheduleId = ctxLog.productionScheduleId;
            log.productionMaterialReturnId = ctxLog.productionMaterialReturnId;
            log.productionMaterialReturnItemId = ctxLog.productionMaterialReturnItemId;
            log.materialTransferId = ctxLog.materialTransferId;
            log.inventoryTransferOrderId = ctxLog.inventoryTransferOrderId;
            log.inventoryTransferOrderItemId = ctxLog.inventoryTransferOrderItemId;
            log.materialPurchaseReturnId = ctxLog.materialPurchaseReturnId;
            log.materialPurchaseReturnItemId = ctxLog.materialPurchaseReturnItemId;
            log.inventoryCollateOrderId = ctxLog.inventoryCollateOrderId;
            log.inventoryCollateOrderItemId = ctxLog.inventoryCollateOrderItemId;
            log.sampleReceiptId = ctxLog.sampleReceiptId;
            log.sampleReceiptItemId = ctxLog.sampleReceiptItemId;
            log.sampleOrderId = ctxLog.sampleOrderId;
            log.sampleOrderReceiptId = ctxLog.sampleOrderReceiptId;
            log.sampleOrderDeliveryId = ctxLog.sampleOrderDeliveryId;
            log.sampleUsageId = ctxLog.sampleUsageId;
            log.sampleUsageItemId = ctxLog.sampleUsageItemId;
        }
        return log;
    }

    public static InventoryLog createReturnLog(Inventory inventory, InventoryLogOperation operation, BigDecimal changeQty,
                                               Long materialPurchaseReturnId, Long materialPurchaseReturnItemId, Long materialPurchaseId, Long productionMaterialReceiptItemId) {
        var log = create(inventory, InventoryLogWay.OUT, operation, changeQty, null);
        log.materialPurchaseReturnId = materialPurchaseReturnId;
        log.materialPurchaseReturnItemId = materialPurchaseReturnItemId;
        log.materialPurchaseId = materialPurchaseId;
        log.materialPurchaseReceiptItemId = productionMaterialReceiptItemId;
        return log;
    }
}
