package com.motiveschina.erp.domain.bulk.order;

import com.motiveschina.erp.domain.bulk.budget.BulkBudget;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetItem;
import com.motiveschina.erp.domain.bulk.material.BulkBom;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotation;
import com.motiveschina.erp.domain.production.report.ProductionReport;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;


@Table(name = "bulk_order")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkOrder extends AbstractDomainRoot {

    // 订单编号(系统生成)
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    // 所属部门
    @Column(name = "dept_id")
    private Long deptId;

    // 订单日期
    @Column(name = "order_date")
    private LocalDate orderDate;

    // 款式信息
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    // 款描述
    @Column(name = "style_description", length = 500)
    private String styleDescription;

    // PO号
    @Column(name = "po", length = 50)
    private String po;

    // PO子单号
    @Column(name = "po_item", length = 50)
    private String poItem;

    // 成衣单价
    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice;

    // 大货交期日期
    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    // 交货地址
    @Column(name = "delivery_address")
    private String deliveryAddress;

    // 订单样图 (可选)
    @Column(name = "image", length = 500)
    private String image;

    // 客户信息
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quotation_id")
    private BulkQuotation quotation;

    // 报价状态
    @Enumerated(EnumType.STRING)
    @Column(name = "quotation_status", length = 20)
    private CompleteStatus quotationStatus = CompleteStatus.PENDING;

    // 订单预算
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "budget_id")
    private BulkBudget budget;

    // 订单预算明细
    @OneToOne
    @JoinColumn(name = "budget_item_id")
    private BulkBudgetItem budgetItem;

    // 预算状态
    @Enumerated(EnumType.STRING)
    @Column(name = "budget_status", length = 20)
    private CompleteStatus budgetStatus = CompleteStatus.PENDING;

    // 大货物料清单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bom_id")
    private BulkBom bom;

    // 工艺书ID
    @Column(name = "technic_id")
    private Long technicId;

    // 币种 (人民币、美元等)
    @Column(name = "currency", length = 20)
    private String currency;

    // 尺码
    @Type(JsonType.class)
    @Column(name = "sizes", columnDefinition = "JSON")
    private List<String> sizes = new ArrayList<>();

    // 颜色
    @Column(name = "color", length = 100)
    private String color;


    // 价格条款（如 FOB、CIF）
    @Column(name = "incoterms", length = 50)
    private String incoterms;

    // 结汇方式（如 电汇TT、信用证LC）
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    // 主面料
    @Column(name = "main_fabric", length = 200)
    private String mainFabric;

    // 主面料成分（用户随意录入）
    @Column(name = "main_composition", length = 200)
    private String mainComposition;

    // 接单工厂
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory takingFactory;

    // 订单状态
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private BulkOrderStatus status = BulkOrderStatus.DRAFT;

    // 订单总金额（根据单价×件数自动计算）
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalOrderAmount;

    // 大货件数总数(根据订单明细自动计算)
    @Column(name = "total_quantity")
    private Integer totalOrderQuantity;

    // 排产预计金额(根据排产自动计算)
    @Column(name = "scheduled_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal scheduledAmount;

    // 已排产数量(根据排产自动计算)
    @Column(name = "scheduled_quantity")
    private Integer scheduledQuantity = 0;

    // 已生产数量(根据生产报告自动计算)
    @Column(name = "produced_quantity")
    private Integer producedQuantity = 0;

    // 生产完成状态
    @Enumerated(EnumType.STRING)
    @Column(name = "production_status", length = 20)
    private CompleteStatus productionStatus = CompleteStatus.PENDING;

    // 排产完成状态
    @Enumerated(EnumType.STRING)
    @Column(name = "schedule_status", length = 20)
    private CompleteStatus scheduleStatus = CompleteStatus.PENDING;

    // 备注
    @Column(name = "remark", length = 500)
    private String remark;

    // 订单色码数量明细
    @OneToMany(mappedBy = "bulkOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BulkOrderItem> items = new ArrayList<>();

    @PrePersist
    @PreUpdate
    public void tidy() {
        this.totalOrderQuantity = this.items.stream()
            .mapToInt(BulkOrderItem::getTotalQuantity)
            .sum();
        this.totalOrderAmount = this.unitPrice.multiply(BigDecimal.valueOf(this.totalOrderQuantity));
        this.sizes = this.items.stream()
            .map(BulkOrderItem::getSize)
            .distinct()
            .toList();
    }

    public Optional<BulkOrderItem> findItem(Long itemId) {
        if (itemId == null) {
            return Optional.empty();
        }
        return this.items.stream()
            .filter(item -> item.hasTheSameId(itemId))
            .findFirst();
    }

    public BulkOrderItem createNewItem() {
        var item = new BulkOrderItem();
        item.setBulkOrder(this);
        this.items.add(item);
        return item;
    }

    public void removeItems(List<Long> itemIds) {
        this.items.removeIf(item -> itemIds.contains(item.getId()));
        this.tidy();
    }

    public void applyQuotation(BulkQuotation quotation) {
        this.quotation = quotation;
        this.quotationStatus = CompleteStatus.COMPLETED;
    }

    public boolean isEffective() {
        return this.status == BulkOrderStatus.EFFECTIVE;
    }

    /**
     * 更新排产进度
     */
    public void updateScheduleProgress(List<ProductionSchedule> schedules) {
        this.scheduledQuantity = schedules.stream()
            .mapToInt(schedule -> schedule.getQuantity() != null ? schedule.getQuantity() : 0)
            .sum();

        var sum = schedules.stream()
            .map(ProductionSchedule::getProductionAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.scheduledAmount = sum.setScale(DomainConstants.DECIMAL_SCALE, java.math.RoundingMode.HALF_UP);
    }

    /**
     * 更新生产进度
     */
    public void updateProductionProgress(List<ProductionReport> reports) {
        this.producedQuantity = reports.stream()
            .mapToInt(ProductionReport::getOfflineQuantity)
            .sum();
    }


}
