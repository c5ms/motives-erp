package com.motiveschina.erp.domain.bulk.order;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.style.Style;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationItem;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.core.jpa.StringListConverter;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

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
@NamedEntityGraph(name = "BulkOrder.withDetails", attributeNodes = {
    @NamedAttributeNode("items"),
    @NamedAttributeNode("customer"),
    @NamedAttributeNode("style")
})
public class BulkOrder extends AbstractDomainRoot {
    public static final String GRAPH_WITH_DETAILS="BulkOrder.withDetails";

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "订单状态无效");
    public static final ErrorCode ORDER_SUBMIT_ERROR_QUOTE_UNBOUND = SimpleErrorCode.of("ORDER_SUBMIT_ERROR_QUOTE_UNBOUND", "订单需要绑定报价才能提交");

    /**
     * 订单编号(系统生成)
     */
    @Convert(converter = NoJpaConverter.class)
    @Column(name = "order_no", unique = true, length = 50)
    private No no;

    /**
     * 订单日期
     */
    @Column(name = "order_date", nullable = false)
    private LocalDate orderDate;

    /**
     * 款号
     */
    @Column(name = "style_no",  length = 50)
    private String styleNo;

    /**
     * 款描述
     */
    @Column(name = "style_description", length = 500)
    private String styleDescription;

    /**
     * 客户单号
     */
    @Column(name = "customer_order_no",  length = 50)
    private String customerOrderNo;

    /**
     * 客户子单号
     */
    @Column(name = "customer_order_item_no", length = 50)
    private String customerOrderItemNo;

    /**
     * 成衣单价
     */
    @Column(name = "unit_price", precision = 18, scale = 8)
    private BigDecimal unitPrice;

    /**
     * 大货交期日期
     */
    @Column(name = "delivery_date", nullable = false)
    private LocalDate deliveryDate;

    /**
     * 交货地址
     */
    @Column(name = "delivery_address")
    private String deliveryAddress;

    /**
     * 订单样图 (可选)
     */
    @Column(name = "image", length = 500)
    private String image;

    /**
     * 客户信息
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    /**
     * 款式信息
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    /**
     * 报价单ID
     */
    @Column(name = "quotation_id")
    private Long quotationId;

    /**
     * 报价单明细ID
     */
    @Column(name = "quotation_item_id")
    private Long quotationItemId;

    /**
     * 报价成本
     */
    @Column(name = "quotation_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quotationCost;

    /**
     * 报价单价
     */
    @Column(name = "quotation_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quotationPrice;

    /**
     * 报价GP
     */
    @Column(name = "quotation_gp", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quotationGp;


    /**
     * 大货预算ID
     */
    @Column(name = "bulk_budget_id")
    private Long bulkBudgetId;

    /**
     * 预算明细ID
     */
    @Column(name = "bulk_budget_item_id")
    private Long bulkBudgetItemId;

    /**
     * 预算成本
     */
    @Column(name = "budget_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal budgetCost;

    /**
     * 预算毛利率
     */
    @Column(name = "budget_gp", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal budgetGp;

    /**
     * 大货计划ID
     */
    @Column(name = "bulk_plan_id")
    private Long bulkPlanId;

    /**
     * 品名
     */
    @Column(name = "product_name", length = 50)
    private String productName;

    /**
     * 币种 (人民币、美元等)
     */
    @Column(name = "currency",  length = 20)
    private String currency;

    /**
     * 单位（如 件、套）
     */
    @Column(name = "unit")
    private String unit;

    /**
     * 尺码
     */
    @Convert(converter = StringListConverter.class)
    @Column(name = "sizes", columnDefinition = "JSON")
    private List<String> sizes = new ArrayList<>();

    /**
     * 颜色
     */
    @Convert(converter = StringListConverter.class)
    @Column(name = "colors", columnDefinition = "JSON")
    private List<String> colors = new ArrayList<>();

    /**
     * 大货件数总数（自动合计分色用量）
     */
    @Column(name = "total_quantity")
    private Integer totalQuantity;

    /**
     * 季节（如“春”“秋”）
     */
    @Column(name = "season", length = 50)
    private String season;

    /**
     * 价格条款（如FOB、CIF）
     */
    @Column(name = "incoterms", length = 50)
    private String incoterms;

    /**
     * 结汇方式（如 电汇TT、信用证LC"）
     */
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    /**
     * 主面料
     */
    @Column(name = "main_fabric", length = 200)
    private String mainFabric;

    /**
     * 订单状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status",  length = 20)
    private BulkOrderStatus status = BulkOrderStatus.DRAFT;

    /**
     * 报价状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "quotation_status",  length = 20)
    private BulkOrderQuotationStatus quotationStatus = BulkOrderQuotationStatus.PENDING;

    /**
     * 预算状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "budget_status",  length = 20)
    private BulkOrderBudgetStatus budgetStatus = BulkOrderBudgetStatus.PENDING;



    /**
     * 排产状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "schedule_status",  length = 20)
    private BulkOrderScheduleStatus scheduleStatus = BulkOrderScheduleStatus.PENDING;

    /**
     * 备注
     */
    @Column(name = "remark")
    private String remark;

    /**
     * 订单色码数量明细
     */
    @OneToMany(mappedBy = "bulkOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BulkOrderItem> items = new ArrayList<>();

    /**
     * 计算并设置大货件数总数
     * 根据订单明细项的数量自动合计
     */
    public void calculateTotalQuantity() {
        this.totalQuantity = this.items.stream()
            .mapToInt(BulkOrderItem::getTotalQuantity)
            .sum();
    }

    // 计算订单所有的颜色集合
    public void summarizeColors() {
        this.colors = this.items.stream()
            .map(BulkOrderItem::getColorCode)
            .distinct()
            .toList();
    }

    // 计算订单所有的尺码集合
    public void summarizeSizes() {
        this.sizes = this.items.stream()
            .map(BulkOrderItem::getSize)
            .distinct()
            .toList();
    }

    public void tidyState() {
        this.calculateTotalQuantity();
        this.summarizeColors();
        this.summarizeSizes();
    }

    public boolean isEffective() {
        return this.status == BulkOrderStatus.EFFECTIVE;
    }

    public Optional<BulkOrderItem> findItem(Long itemId) {
        if (itemId == null) {
            return Optional.empty();
        }
        return this.items.stream()
            .filter(item -> Objects.equals(item.getId(), itemId))
            .findFirst();
    }

    public BulkOrderItem createNewItem() {
        var item = new BulkOrderItem();
        item.setBulkOrder(this);
        this.items.add(item);
        return item;
    }

    public List<BulkOrderItem> removeItems(List<Long> itemIds) {
        var removed = itemIds.stream()
            .map(this::findItem)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .toList();
        this.items.removeAll(removed);
        calculateTotalQuantity();
        return removed;
    }

    public void applyQuotation(BulkQuotationItem item) {
        this.quotationId = item.getBulkQuotation().getId();
        this.quotationItemId = item.getId();
        this.quotationCost = item.getUnitCost();
        this.quotationPrice = item.getUnitPrice();
        this.quotationGp = item.getGp();
        this.quotationStatus = BulkOrderQuotationStatus.COMPLETED;
    }

    public void submit() {
        AssertionUtils.must(this.status == BulkOrderStatus.DRAFT, BulkOrder.INVALID_STATUS);
        AssertionUtils.must(this.quotationStatus == BulkOrderQuotationStatus.COMPLETED, BulkOrder.ORDER_SUBMIT_ERROR_QUOTE_UNBOUND);
        setStatus(BulkOrderStatus.EFFECTIVE);
    }

    public void completeSchedule() {
        this.scheduleStatus = BulkOrderScheduleStatus.COMPLETED;
    }

    public void pendingSchedule() {
        this.scheduleStatus = BulkOrderScheduleStatus.IN_PROGRESS;
    }

}
