package com.motiveschina.erp.domain.inventory.transaction;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.develop.delivery.SampleOrderDelivery;
import com.motiveschina.erp.domain.develop.order.SampleOrder;
import com.motiveschina.erp.domain.develop.receive.SampleOrderReceipt;
import com.motiveschina.erp.domain.develop.usage.SampleUsage;
import com.motiveschina.erp.domain.inventory.collate.StockCollateOrder;
import com.motiveschina.erp.domain.inventory.collate.StockCollateOrderItem;
import com.motiveschina.erp.domain.inventory.stock.Stock;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferSchedule;
import com.motiveschina.erp.domain.inventory.transfer.StockTransferOrder;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrder;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturn;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnItem;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturnItem;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.springframework.lang.NonNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 库存交易日志 - 记录一次入出库操作
 */
@Getter
@Setter(AccessLevel.PUBLIC)
@Entity
@Table(name = "stock_transaction")
public class StockTransaction extends AbstractDomainRoot {

    // 关联库存
    @NonNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_id")
    private Stock stock;

    /**
     * 变动方向：入库 / 出库
     */
    @Column(name = "direction")
    @Enumerated(EnumType.STRING)
    private StockTransactionType direction;

    // 操作类型
    @Column(name = "biz")
    @Enumerated(EnumType.STRING)
    private StockTransactionBiz biz;

    // 操作时间（记录写入时间）
    @Column(name = "transaction_time")
    private LocalDateTime transactionTime;

    /**
     * 业务日期：业务实际发生日期，仅部分业务可填（如收料取收料日期）
     */
    @Column(name = "business_date")
    private LocalDate businessDate;

    // 变动数量（入库为正，出库为负）
    @Column(name = "change_qty")
    private BigDecimal changeQty;

    // ========== 关联单据（全部使用实体关联）==========

    // 关联大货订单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    // 关联采购计划
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_schedule_id")
    private MaterialPurchaseSchedule purchaseSchedule;

    // 关联采购单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id")
    private MaterialPurchaseOrder purchaseOrder;

    // 关联采购入库单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_receipt_id")
    private MaterialPurchaseReceipt purchaseReceipt;

    // 关联采购入库单明细
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_receipt_item_id")
    private MaterialPurchaseReceiptItem purchaseReceiptItem;

    // 关联采购退货单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_return_id")
    private MaterialPurchaseReturn purchaseReturn;

    // 关联采购退货单明细
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_return_item_id")
    private MaterialPurchaseReturnItem purchaseReturnItem;

    // 关联生产计划
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_schedule_id")
    private ProductionSchedule productionSchedule;

    // 关联生产退料单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_return_id")
    private ProductionMaterialReturn productionReturn;

    // 关联生产退料单明细
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_return_item_id")
    private ProductionMaterialReturnItem productionReturnItem;

    // 关联采购调拨计划
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_transfer_id")
    private MaterialTransferSchedule materialTransfer;

    // 关联库存 v2 调拨单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_transfer_order_id")
    private StockTransferOrder stockTransferOrder;

    // 关联盘点单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collate_order_id")
    private StockCollateOrder collateOrder;

    // 关联盘点单明细
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collate_order_item_id")
    private StockCollateOrderItem collateOrderItem;

    // 关联打样单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_order_id")
    private SampleOrder sampleOrder;

    // 关联打样单入库
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_order_receipt_id")
    private SampleOrderReceipt sampleOrderReceipt;

    // 关联打样单交付
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_order_delivery_id")
    private SampleOrderDelivery sampleOrderDelivery;

    // 关联样衣领用
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_usage_id")
    private SampleUsage sampleUsage;

    // 关联样衣领用明细
    @Column(name = "sample_usage_item_id")
    private Long sampleUsageItemId;

    public static StockTransaction in(Stock stock, StockTransactionBiz biz, BigDecimal qty){
        return in(stock, biz, qty, null);
    }

    public static StockTransaction out(Stock stock, StockTransactionBiz biz, BigDecimal qty){
        return out(stock, biz, qty, null);
    }

    /**
     * 入库。业务日期仅记到年月日，操作时间默认当前时间（时分秒）。
     */
    public static StockTransaction in(Stock stock, StockTransactionBiz biz, BigDecimal qty, LocalDate businessDate) {
        var transaction = new StockTransaction();
        transaction.stock = stock;
        transaction.direction = StockTransactionType.IN;
        transaction.biz = biz;
        transaction.changeQty = qty != null ? qty.abs() : BigDecimal.ZERO;
        transaction.businessDate = businessDate;
        transaction.transactionTime =LocalDateTime.now();
        return transaction;
    }

    /**
     * 出库（数量为负）。业务日期仅记到年月日，操作时间默认当前时间（时分秒）。
     */
    public static StockTransaction out(Stock stock, StockTransactionBiz biz, BigDecimal qty, LocalDate businessDate) {
        var transaction = new StockTransaction();
        transaction.stock = stock;
        transaction.direction = StockTransactionType.OUT;
        transaction.biz = biz;
        transaction.changeQty = qty != null ? qty.abs().negate() : BigDecimal.ZERO;
        transaction.businessDate = businessDate;
        transaction.transactionTime =  LocalDateTime.now();
        return transaction;
    }

}
