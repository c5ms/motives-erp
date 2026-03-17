package com.motiveschina.erp.domain.inventory.stock;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.develop.order.SampleOrder;
import com.motiveschina.erp.domain.develop.receive.SampleOrderReceipt;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrder;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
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
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存主实体 - 记录物料的存储状态
 */
@Getter
@Setter(AccessLevel.PUBLIC)
@Entity
@Table(name = "stock")
public class Stock extends AbstractDomainRoot {

    // 库存状态：正常/出清
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private StockStatus status;

    // 库存类型：大货物料/客户备料/自主备料/生产余料/样衣
    @Column(name = "stock_type")
    @Enumerated(EnumType.STRING)
    private StockType stockType;

    // 款式
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    // 物料
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    // 关联客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 关联大货单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    // 关联采购单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_order_id")
    private MaterialPurchaseOrder materialPurchaseOrder;

    // 关联采购
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_id")
    private MaterialPurchaseSchedule materialPurchaseSchedule;

    // 关联调拨
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_transfer_id")
    private MaterialTransferSchedule materialTransfer;

    // 关联打样单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_order_id")
    private SampleOrder sampleOrder;

    // 关联工厂 (大货物料使用)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    // 关联仓库 (备料/余料/样衣使用)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    // 关联供应商 (从物料自动带出)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    // 单价
    @Column(name = "unit_price")
    private BigDecimal unitPrice;

    // 库存数量：总数、可用数、锁定数
    @Embedded
    private StockQty quantity;

    // 总价值 = 单价 × 总数量
    @Column(name = "total_value")
    private BigDecimal totalValue;

    // 是否共享：所有部门可用
    @Column(name = "is_shared")
    private Boolean shared = false;

    // 是否锁定：禁止变动
    @Column(name = "is_locked")
    private Boolean locked = false;

    // 最后入库时间
    @Column(name = "stock_in_time")
    private LocalDateTime stockInTime;

    // 最后出库时间
    @Column(name = "stock_out_time")
    private LocalDateTime stockOutTime;

    /**
     * 根据采购计划创建大货物料/备料库存（采购收料入库时使用）。能从 schedule 取到的关联在此处写入，其余由调用方按 id 加载后 set。
     */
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

    public static StockType toStockType(MaterialRequestPurpose purpose) {
        if (purpose == null) return StockType.BULK_MATERIAL;
        return switch (purpose) {
            case PREPARE_FOR_CUSTOMER -> StockType.CUSTOMER_PREPARE_MATERIAL;
            case PREPARE_FOR_INTERNAL -> StockType.INTERNAL_PREPARE_MATERIAL;
            default -> StockType.BULK_MATERIAL;
        };
    }

    /**
     * 样衣库存：签收入库时创建，按款+客户维度
     */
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

    /**
     * 调拨收料：在目标工厂创建新库存，维度与源库存一致（物料、供应商、类型、大货/客户等），工厂为收料工厂
     */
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

    /**
     * 根据交易汇总结果更新数量与状态（由 sum(StockTransaction.changeQty) 得到 totalQty 后调用）
     */
    public void updateQuantity(BigDecimal totalQty) {
        BigDecimal effectiveTotalQty = totalQty != null ? totalQty : BigDecimal.ZERO;
        quantity = StockQty.of(effectiveTotalQty);
        totalValue = quantity.calculateTotalValue(unitPrice);
        status = quantity.isEmpty() ? StockStatus.EMPTY : StockStatus.NORMAL;
    }

    public void updateStockOutTime(LocalDateTime time) {
        this.stockOutTime = time;
    }

    public boolean isEmpty() {
        return quantity != null && quantity.isEmpty();
    }

    public void validateCanCancel() {
        AssertionUtils.must(!isEmpty(), "当前库存已被使用，无法退回");
        AssertionUtils.must(!Boolean.TRUE.equals(locked), "库存已被锁定，无法操作");
        AssertionUtils.must(quantity == null || quantity.getLockedQty().compareTo(BigDecimal.ZERO) <= 0, "存在锁定数量的库存不能退回");
    }
}
