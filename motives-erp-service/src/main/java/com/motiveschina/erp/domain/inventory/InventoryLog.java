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


    //物料采购计划
    @Column(name = "rel_material_purchase_id")
    private Long materialPurchaseId;
    // 收料单（通用）
    @Column(name = "production_material_receiptId")
    private Long productionMaterialReceiptId;
    // 收料单item（通用）
    @Column(name = "production_material_receipt_item_id")
    private Long productionMaterialReceiptItemId;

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
        }
        return log;
    }
}
