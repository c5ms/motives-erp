package com.motiveschina.erp.domain.inventory.stock;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.develop.order.SampleOrder;
import com.motiveschina.erp.domain.develop.receive.SampleOrderReceipt;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrder;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferSchedule;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.domain.sys.warehouse.Warehouse;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@FieldNameConstants
@Entity
@Table(name = "stock")
public class Stock extends AbstractDomainRoot {

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private StockStatus status;

    @Column(name = "stock_type")
    @Enumerated(EnumType.STRING)
    private StockType stockType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_order_id")
    private MaterialPurchaseOrder materialPurchaseOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_id")
    private MaterialPurchaseSchedule materialPurchaseSchedule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_transfer_id")
    private MaterialTransferSchedule materialTransfer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_order_id")
    private SampleOrder sampleOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "unit_price")
    private BigDecimal unitPrice;

    @Embedded
    private StockQty quantity;

    @Column(name = "total_value")
    private BigDecimal totalValue;

    @Column(name = "is_shared")
    private Boolean shared = false;

    @Column(name = "is_locked")
    private Boolean locked = false;

    @Column(name = "stock_in_time")
    private LocalDateTime stockInTime;

    @Column(name = "stock_out_time")
    private LocalDateTime stockOutTime;

    public static Stock createForPurchase(MaterialPurchaseSchedule schedule, Factory factory, BigDecimal unitPrice, LocalDateTime stockInTime) {
        Stock newStock = new Stock();
        newStock.status = StockStatus.NORMAL;
        newStock.stockType = toStockType(schedule.getPurpose());
        newStock.customer = schedule.getCustomer();
        newStock.materialPurchaseSchedule = schedule;
        newStock.factory = factory;
        newStock.material = schedule.getMaterial();
        newStock.supplier = schedule.getSupplier();
        newStock.unitPrice = unitPrice != null ? unitPrice : BigDecimal.ZERO;
        newStock.quantity = StockQty.zero();
        newStock.totalValue = BigDecimal.ZERO;
        newStock.shared = false;
        newStock.locked = false;
        newStock.stockInTime = stockInTime != null ? stockInTime : LocalDateTime.now();
        newStock.stockOutTime = null;
        if (schedule.getBulkOrder() != null) {
            newStock.bulkOrder = schedule.getBulkOrder();
        }
        if (schedule.getPurchaseOrder() != null) {
            newStock.materialPurchaseOrder = schedule.getPurchaseOrder();
        }
        return newStock;
    }

    public static Stock createForPurchaseReceipt(MaterialPurchaseReceiptItem item, BigDecimal unitPrice, LocalDateTime stockInTime) {
        Stock newStock = new Stock();
        newStock.status = StockStatus.NORMAL;
        newStock.stockType = StockType.BULK_MATERIAL;
        newStock.factory = item.getReceiveFactory();
        newStock.material = item.getMaterial();
        newStock.supplier = item.getSupplier();
        newStock.unitPrice = unitPrice != null ? unitPrice : BigDecimal.ZERO;
        newStock.quantity = StockQty.zero();
        newStock.totalValue = BigDecimal.ZERO;
        newStock.shared = false;
        newStock.locked = false;
        newStock.stockInTime = stockInTime != null ? stockInTime : LocalDateTime.now();
        newStock.stockOutTime = null;
        if (item.getProductionSchedule() != null) {
            newStock.bulkOrder = item.getProductionSchedule().getBulkOrder();
        }
        return newStock;
    }

    public static Stock createForSampleReceipt(SampleOrder order, SampleOrderReceipt receipt, Style style, Customer customer, LocalDateTime stockInTime) {
        Stock newStock = new Stock();
        newStock.status = StockStatus.NORMAL;
        newStock.stockType = StockType.SAMPLE_GARMENT;
        newStock.sampleOrder = order;
        newStock.style = style;
        newStock.customer = customer;
        newStock.unitPrice = BigDecimal.ZERO;
        newStock.quantity = StockQty.zero();
        newStock.totalValue = BigDecimal.ZERO;
        newStock.shared = false;
        newStock.locked = false;
        newStock.stockInTime = stockInTime != null ? stockInTime : LocalDateTime.now();
        newStock.stockOutTime = null;
        return newStock;
    }

    public static Stock createForTransferReceive(Stock sourceStock, MaterialTransferSchedule schedule, Factory receiveFactory, LocalDateTime stockInTime) {
        Stock newStock = new Stock();
        newStock.status = StockStatus.NORMAL;
        newStock.stockType = sourceStock.getStockType();
        newStock.material = sourceStock.getMaterial();
        newStock.supplier = sourceStock.getSupplier();
        newStock.factory = receiveFactory;
        newStock.bulkOrder = sourceStock.getBulkOrder();
        newStock.customer = sourceStock.getCustomer();
        newStock.materialPurchaseSchedule = sourceStock.getMaterialPurchaseSchedule();
        newStock.materialPurchaseOrder = sourceStock.getMaterialPurchaseOrder();
        newStock.materialTransfer = schedule;
        newStock.unitPrice = schedule.getUnitPrice() != null ? schedule.getUnitPrice() : (sourceStock.getUnitPrice() != null ? sourceStock.getUnitPrice() : BigDecimal.ZERO);
        newStock.quantity = StockQty.zero();
        newStock.totalValue = BigDecimal.ZERO;
        newStock.shared = false;
        newStock.locked = false;
        newStock.stockInTime = stockInTime != null ? stockInTime : LocalDateTime.now();
        newStock.stockOutTime = null;
        return newStock;
    }

    public void updateQuantity(BigDecimal totalQty) {
        BigDecimal effectiveTotalQty = totalQty != null ? totalQty : BigDecimal.ZERO;
        quantity = StockQty.of(effectiveTotalQty);
        totalValue = quantity.calculateTotalValue(unitPrice);
        status = quantity.isEmpty() ? StockStatus.EMPTY : StockStatus.NORMAL;
    }

    public boolean isEmpty() {
        return quantity != null && quantity.isEmpty();
    }

    public void validateCanCancel() {
        AssertionUtils.must(!isEmpty(), "当前库存已被使用，无法退回");
        AssertionUtils.must(!Boolean.TRUE.equals(locked), "库存已被锁定，无法操作");
        AssertionUtils.must(quantity == null || quantity.getLockedQty().compareTo(BigDecimal.ZERO) <= 0, "存在锁定数量的库存不能退回");
    }

    public static StockType toStockType(MaterialRequestPurpose purpose) {
        if (purpose == null) return StockType.BULK_MATERIAL;
        return switch (purpose) {
            case PREPARE_FOR_CUSTOMER -> StockType.CUSTOMER_PREPARE_MATERIAL;
            case PREPARE_FOR_INTERNAL -> StockType.INTERNAL_PREPARE_MATERIAL;
            default -> StockType.BULK_MATERIAL;
        };
    }

    public static Stock createForLeftover(com.motiveschina.erp.domain.production.material.ProductionMaterialRequest request, LocalDateTime stockInTime) {
        Stock newStock = new Stock();
        newStock.status = StockStatus.NORMAL;
        newStock.stockType = StockType.BULK_LEFTOVER;
        newStock.material = request.getMaterial();
        newStock.supplier = request.getSupplier();
        newStock.factory = request.getFactory();
        newStock.bulkOrder = request.getBulkOrder();
        newStock.customer = request.getCustomer();
        newStock.unitPrice = BigDecimal.ZERO; // 余料单价可默认为 0，后续迭代可引入单价逻辑
        newStock.quantity = StockQty.zero();
        newStock.totalValue = BigDecimal.ZERO;
        newStock.shared = false;
        newStock.locked = false;
        newStock.stockInTime = stockInTime != null ? stockInTime : LocalDateTime.now();
        newStock.stockOutTime = null;
        return newStock;
    }
}