package com.motiveschina.erp.domain.order;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.order.support.SalesOrderBudgetConverter;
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


@Table(name = "sales_order")
@Entity
@Getter
@Setter
@FieldNameConstants
public class SalesOrder extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "订单状态无效");
    public static final ErrorCode INVALID_BUDGET_STATUS = SimpleErrorCode.of("INVALID_BUDGET_STATUS", "订单预算状态无效");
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
    @Column(name = "style_no", nullable = false, length = 50)
    private String styleNo;

    /**
     * 款描述
     */
    @Column(name = "style_description", length = 500)
    private String styleDescription;

    /**
     * 订单类型 内外贸
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "order_type", nullable = false, length = 20)
    private SalesOrderType orderType;

    /**
     * 客户单号
     */
    @Column(name = "customer_order_no", nullable = false, length = 50)
    private String customerOrderNo;

    /**
     * 客户子单号
     */
    @Column(name = "customer_order_item_no", length = 50)
    private String customerOrderItemNo;

    /**
     * 成衣单件预算项构成
     */
    @Convert(converter = SalesOrderBudgetConverter.class)
    @Column(name = "budget",nullable = false)
    private SalesOrderBudget budget = SalesOrderBudget.empty();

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
     * 大货计划ID
     */
    @Column(name = "plan_id")
    private Long planId;

    /**
     * 品名
     */
    @Column(name = "product_name", length = 50)
    private String productName;

    /**
     * 币种 (人民币、美元等)
     */
    @Column(name = "currency", nullable = false, length = 20)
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
     * 结汇方式（如 电汇TT、信用证LC”）
     */
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    /**
     * 订单状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SalesOrderStatus status = SalesOrderStatus.DRAFT;

    /**
     * 报价状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "quotation_status", nullable = false, length = 20)
    private SalesOrderQuotationStatus quotationStatus = SalesOrderQuotationStatus.PENDING;

    /**
     * 预算状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "budget_status", nullable = false, length = 20)
    private SalesOrderBudgetStatus budgetStatus = SalesOrderBudgetStatus.PENDING;

    /**
     * 排产状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "schedule_status", nullable = false, length = 20)
    private SalesOrderScheduleStatus scheduleStatus = SalesOrderScheduleStatus.PENDING;

    /**
     * 备注
     */
    @Column(name = "remark")
    private String remark;

    /**
     * 订单色码数量明细
     */
    @OneToMany(mappedBy = "salesOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SalesOrderItem> items = new ArrayList<>();

    /**
     * 工艺说明
     */
    @OneToMany(mappedBy = "salesOrder", cascade = CascadeType.ALL)
    private List<SalesOrderProcessDescription> processDescriptions = Lists.newArrayList();

    /**
     * 计算并设置大货件数总数
     * 根据订单明细项的数量自动合计
     */
    public void calculateTotalQuantity() {
        this.totalQuantity = this.items.stream()
            .mapToInt(SalesOrderItem::getTotalQuantity)
            .sum();
    }

    // 计算订单所有的颜色集合
    public void summarizeColors() {
        this.colors = this.items.stream()
            .map(SalesOrderItem::getColor)
            .distinct()
            .toList();
    }

    // 计算订单所有的尺码集合
    public void summarizeSizes() {
        this.sizes = this.items.stream()
            .map(SalesOrderItem::getSize)
            .distinct()
            .toList();
    }

    public void tidyState() {
        this.calculateTotalQuantity();
        this.summarizeColors();
        this.summarizeSizes();
    }


    public boolean isEffective() {
        return this.status == SalesOrderStatus.EFFECTIVE;
    }


    public Optional<SalesOrderItem> findItem(Long itemId) {
        if (itemId == null) {
            return Optional.empty();
        }
        return this.items.stream()
            .filter(item -> Objects.equals(item.getId(), itemId))
            .findFirst();
    }

    public SalesOrderItem createNewItem() {
        var item = new SalesOrderItem();
        item.setSalesOrder(this);
        this.items.add(item);
        return item;
    }

    public List<SalesOrderItem> removeItems(List<Long> itemIds) {
        var removed = itemIds.stream()
            .map(this::findItem)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .toList();
        this.items.removeAll(removed);
        calculateTotalQuantity();
        return removed;
    }


    public void applyQuotation(QuotationItem item) {
        this.quotationId = item.getQuotation().getId();
        this.quotationItemId = item.getId();
        this.quotationStatus = SalesOrderQuotationStatus.COMPLETED;
    }

    public void applyBudget(SalesOrderBudget budget) {
        AssertionUtils.must(this.budgetStatus != SalesOrderBudgetStatus.COMPLETED, SalesOrder.INVALID_BUDGET_STATUS);
        this.budget = budget;
        this.budgetStatus = budget.isEffective() ? SalesOrderBudgetStatus.DRAFT : SalesOrderBudgetStatus.PENDING;
    }

    public void submitBudget() {
        AssertionUtils.must(this.budgetStatus == SalesOrderBudgetStatus.DRAFT, SalesOrder.INVALID_BUDGET_STATUS);
        this.budgetStatus = SalesOrderBudgetStatus.COMPLETED;
    }

    public boolean isBudgetCompleted() {
        return this.budgetStatus == SalesOrderBudgetStatus.COMPLETED;
    }

    public void submit() {
        AssertionUtils.must(this.status == SalesOrderStatus.DRAFT, SalesOrder.INVALID_STATUS);
        AssertionUtils.must(this.quotationStatus == SalesOrderQuotationStatus.COMPLETED, SalesOrder.ORDER_SUBMIT_ERROR_QUOTE_UNBOUND);
        setStatus(SalesOrderStatus.EFFECTIVE);
    }


    public void completeSchedule() {
        this.scheduleStatus = SalesOrderScheduleStatus.COMPLETED;
    }

    public void pendingSchedule() {
        this.scheduleStatus = SalesOrderScheduleStatus.IN_PROGRESS;
    }

}
