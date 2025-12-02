package com.motiveschina.erp.domain.order;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.order.support.SalesOrderBudgetConverter;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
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
import java.math.RoundingMode;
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
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("SALES_ORDER_INVALID_STATUS", "订单状态无效");

    /**
     * 订单编号(系统生成)
     */
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "order_no", unique = true, length = 50)
    private OrderNo orderNo;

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
     * 订单类型 内外贸
     */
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
    @Column(name = "budget")
    private SalesOrderBudget budget;

    /**
     * 成衣单价
     */
    @Column(name = "unit_price", precision = 10, scale = 2)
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
     * 执行规划ID
     */
    @Column(name = "execution_id")
    private Long executionId;

    /**
     * 品名
     */
    @Column(name = "product_name",  length = 50)
    private String productName;

    /**
     * 币种 (人民币、美元等)
     */
    @Column(name = "currency", nullable = false, length = 20)
    private String currency;

    /**
     * 首件样交期日期
     */
    @Column(name = "first_sample_delivery_date")
    private LocalDate firstSampleDeliveryDate;

    /**
     * 船样交期日期
     */
    @Column(name = "ship_sample_delivery_date")
    private LocalDate shipSampleDeliveryDate;

    /**
     * 船样数量，不参与计算
     */
    @Column(name = "ship_sample_quantity")
    private Integer shipSampleQuantity;

    /**
     * 船样备注
     */
    @Column(name = "ship_sample_remark", length = 500)
    private String shipSampleRemark;

    /**
     * 销售样，不参与计算
     */
    @Column(name = "sales_quantity")
    private Integer SalesQuantity;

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
     * 预算状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "budget_status", nullable = false, length = 20)
    private BudgetStatus budgetStatus = BudgetStatus.NONE;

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

    public void bindExecution(Long executionId){
        AssertionUtils.must(this.status == SalesOrderStatus.EFFECTIVE, INVALID_STATUS);
        this.executionId = executionId;
    }

    public void unbindExecution(Long executionId){
        if(Objects.equals(this.executionId ,executionId)){
            this.executionId = null;
        }
    }

    /**
     * 更新订单明细项
     * 如果是已存在的订单，先清空原有数据，然后添加新的明细项
     */
    public void addItems(List<SalesOrderItem> items) {
        if (!isNew()) {
            this.items.clear();
        }
        this.items.addAll(items);
    }

    /**
     * 计算并设置大货件数总数
     * 根据订单明细项的数量自动合计
     */
    public void calculateTotalQuantity() {
        this.totalQuantity = this.items.stream()
            .mapToInt(SalesOrderItem::getQuantity)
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

    @PrePersist
    @PreUpdate
    public void tidyState(){
        this.calculateTotalQuantity();
        this.summarizeColors();
        this.summarizeSizes();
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

    public void removeItems(List<Long> itemIds) {
        this.items.removeIf(item -> itemIds.contains(item.getId()));
        calculateTotalQuantity();
    }

    public void calculateBudget() {
        if (this.budget == null) {
            return;
        }
        if (BudgetStatus.DRAFT.equals(this.budgetStatus)) {
            BigDecimal managementFee = this.budget.getManagementFee() == null ? BigDecimal.ZERO : this.budget.getManagementFee();
            BigDecimal processingFee = this.budget.getProcessingFee() == null ? BigDecimal.ZERO : this.budget.getProcessingFee();
            BigDecimal materialFee = this.budget.getMaterialFee() == null ? BigDecimal.ZERO : this.budget.getMaterialFee();
            BigDecimal shippingFee = this.budget.getShippingFee() == null ? BigDecimal.ZERO : this.budget.getShippingFee();
            BigDecimal otherFee = this.budget.getOtherFee() == null ? BigDecimal.ZERO : this.budget.getOtherFee();

            BigDecimal totalFee = managementFee.add(processingFee)
                .add(materialFee)
                .add(shippingFee)
                .add(otherFee);
            this.budget.setTotalFee(totalFee);
            calculateGP();
        }
    }

    public void calculateGP() {
        if (this.budget == null) {
            return;
        }
        if (this.unitPrice != null && this.budget.getTotalFee() != null && this.unitPrice.compareTo(BigDecimal.ZERO) > 0) {
            var subtract = this.unitPrice.subtract(this.budget.getTotalFee());
            this.budget.setGp(subtract.divide(this.unitPrice, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)));
        } else {
            this.budget.setGp(null);
        }
    }


}
