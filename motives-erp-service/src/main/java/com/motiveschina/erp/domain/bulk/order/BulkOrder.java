package com.motiveschina.erp.domain.bulk.order;

import com.motiveschina.erp.domain.bulk.budget.BulkBudget;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetItem;
import com.motiveschina.erp.domain.bulk.bom.BulkBom;
import com.motiveschina.erp.domain.bulk.vas.VasBom;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotation;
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

    // VAS物料清单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vas_bom_id")
    private VasBom vasBom;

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
    private Integer totalOrderQuantity = 0;

    // 生产状态
    @Enumerated(EnumType.STRING)
    @Column(name = "production_status", length = 20)
    private CompleteStatus productionStatus = CompleteStatus.PENDING;

    // 发货状态
    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_status", length = 20)
    private CompleteStatus deliveryStatus = CompleteStatus.PENDING;

    // 已排产数量（排除已调厂状态）
    @Column(name = "scheduled_qty")
    private Integer scheduledQty = 0;

    // 未排产数量
    @Column(name = "unscheduled_qty")
    private Integer unscheduledQty = 0;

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

    public boolean isEffective() {
        return this.status == BulkOrderStatus.EFFECTIVE;
    }

    public boolean isDelivered() {
        return this.status == BulkOrderStatus.DELIVERED;
    }

    /**
     * 汇总所有 SKU 的已排产数量
     */
    public void updateScheduleProgress() {
        this.scheduledQty = this.items.stream()
            .mapToInt(item -> item.getScheduledQty() != null ? item.getScheduledQty() : 0)
            .sum();
        this.unscheduledQty = this.totalOrderQuantity - this.scheduledQty;
    }

}
