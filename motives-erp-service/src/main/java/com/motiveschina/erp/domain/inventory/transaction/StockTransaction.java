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
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.purchase.request.PurchaseRequest;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseSchedule;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowOrder;
import com.motiveschina.erp.domain.sample.inbound.SampleGarmentInboundOrder;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.springframework.lang.NonNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter(AccessLevel.PUBLIC)
@Entity
@Table(name = "stock_transaction")
public class StockTransaction extends AbstractDomainRoot {

    @NonNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_id")
    private Stock stock;

    @Column(name = "direction")
    @Enumerated(EnumType.STRING)
    private StockTransactionType direction;

    @Column(name = "biz")
    @Enumerated(EnumType.STRING)
    private StockTransactionBiz biz;

    @Column(name = "transaction_time")
    private LocalDateTime transactionTime;

    @Column(name = "business_date")
    private LocalDate businessDate;

    @Column(name = "change_qty")
    private BigDecimal changeQty;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_schedule_id")
    private PurchaseSchedule purchaseSchedule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id")
    private PurchaseRequest purchaseRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_receipt_id")
    private MaterialReceipt materialReceipt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_batch_id")
    private MaterialBatch materialBatch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_schedule_id")
    private ProductionSchedule productionSchedule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_return_id")
    private ProductionMaterialReturn productionReturn;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_transfer_id")
    private MaterialTransferSchedule materialTransfer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_transfer_order_id")
    private StockTransferOrder stockTransferOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collate_order_id")
    private StockCollateOrder collateOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collate_order_item_id")
    private StockCollateOrderItem collateOrderItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_order_id")
    private SampleOrder sampleOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_order_receipt_id")
    private SampleOrderReceipt sampleOrderReceipt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_order_delivery_id")
    private SampleOrderDelivery sampleOrderDelivery;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_usage_id")
    private SampleUsage sampleUsage;

    @Column(name = "sample_usage_item_id")
    private Long sampleUsageItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_garment_borrow_id")
    private SampleGarmentBorrowOrder sampleGarmentBorrowOrder;

    @Column(name = "sample_garment_borrow_item_id")
    private Long sampleGarmentBorrowItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_garment_inbound_order_id")
    private SampleGarmentInboundOrder sampleGarmentInboundOrder;

    @Column(name = "sample_garment_inbound_line_id")
    private Long sampleGarmentInboundLineId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_garment_outbound_order_id")
    private com.motiveschina.erp.domain.sample.outbound.SampleGarmentOutboundOrder sampleGarmentOutboundOrder;

    @Column(name = "sample_garment_outbound_line_id")
    private Long sampleGarmentOutboundLineId;

    public static StockTransaction in(Stock stock, StockTransactionBiz biz, BigDecimal qty) {
        return in(stock, biz, qty, null);
    }

    public static StockTransaction out(Stock stock, StockTransactionBiz biz, BigDecimal qty) {
        return out(stock, biz, qty, null);
    }

    public static StockTransaction in(Stock stock, StockTransactionBiz biz, BigDecimal qty, LocalDate businessDate) {
        var transaction = new StockTransaction();
        transaction.stock = stock;
        transaction.direction = StockTransactionType.IN;
        transaction.biz = biz;
        transaction.changeQty = qty != null ? qty.abs() : BigDecimal.ZERO;
        transaction.businessDate = businessDate;
        transaction.transactionTime = LocalDateTime.now();
        return transaction;
    }

    public static StockTransaction out(Stock stock, StockTransactionBiz biz, BigDecimal qty, LocalDate businessDate) {
        var transaction = new StockTransaction();
        transaction.stock = stock;
        transaction.direction = StockTransactionType.OUT;
        transaction.biz = biz;
        transaction.changeQty = qty != null ? qty.abs().negate() : BigDecimal.ZERO;
        transaction.businessDate = businessDate;
        transaction.transactionTime = LocalDateTime.now();
        return transaction;
    }
}
