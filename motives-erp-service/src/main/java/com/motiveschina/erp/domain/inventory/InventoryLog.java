package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.material.transfer.MaterialTransfer;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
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


    //物料采购计划
    @Column(name = "rel_material_purchase_id")
    private Long materialPurchaseId;
    // 收料单（通用）
    @Column(name = "production_material_receiptId")
    private Long productionMaterialReceiptId;
    // 收料单item（通用）
    @Column(name = "production_material_receipt_item_id")
    private Long productionMaterialReceiptItemId;



    // 生产排产ID
    @Column(name = "production_schedule_id")
    private Long productionScheduleId;
    //核料单
    @Column(name = "production_material_return_id")
    private Long  productionMaterialReturnId;

    //核料单item
    @Column(name = "production_material_return_item_id")
    private Long  productionMaterialReturnItemId;



    //采购调拨计划ID
    @Column(name = "material_transfer_id")
    private Long materialTransferId;

    //调拨单ID
    @Column(name = "inventory_transfer_order_id")
    private Long inventoryTransferOrderId;
    //调拨单item
    @Column(name = "inventory_transfer_order_item_id")
    private Long inventoryTransferOrderItemId;



    //todo 应该存操作人

    public static InventoryLog create(Inventory inventory,InventoryLogWay way, InventoryLogOperation operation, BigDecimal changeQty,InventoryLog ctxLog) {
        var log = new InventoryLog();
        log.inventory = inventory;
        log.way = way;
        log.operation = operation;
        if(way==InventoryLogWay.OUT){
            log.changeQty = changeQty.abs().negate();
        }else {
            log.changeQty = changeQty.abs();
        }
        log.logTime = LocalDateTime.now();
        if (ctxLog != null) {
            log.materialPurchaseId = ctxLog.materialPurchaseId;
            log.productionMaterialReceiptId = ctxLog.productionMaterialReceiptId;
            log.productionMaterialReceiptItemId = ctxLog.productionMaterialReceiptItemId;
            log.productionScheduleId = ctxLog.productionScheduleId;
            log.productionMaterialReturnId = ctxLog.productionMaterialReturnId;
            log.productionMaterialReturnItemId = ctxLog.productionMaterialReturnItemId;
            log.materialTransferId = ctxLog.materialTransferId;
            log.inventoryTransferOrderId = ctxLog.inventoryTransferOrderId;
            log.inventoryTransferOrderItemId = ctxLog.inventoryTransferOrderItemId;
        }
        return log;
    }
}
