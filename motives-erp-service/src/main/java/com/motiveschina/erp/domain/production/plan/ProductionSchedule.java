package com.motiveschina.erp.domain.production.plan;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;


@Entity
@Table(name = "production_schedule")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 生产需求
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private ProductionPlan plan;

    /**
     * 大货订单ID
     */
    @Column(name = "bulk_order_id", nullable = false)
    private Long bulkOrderId;

    /**
     * 排产工厂
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id", nullable = false)
    private Factory factory;

    /**
     * 客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    /**
     * 总排产数量
     */
    @Column(name = "schedule_qty",  precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private Integer quantity = 0;

    /**
     * 排产明细
     */
    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionScheduleItem> items = new ArrayList<>();

    /**
     * 交期
     */
    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    /**
     * 首周日产能
     */
    @Column(name = "first_week_capacity")
    private Integer firstWeekCapacity;


    /**
     * 次周日产能
     */
    @Column(name = "second_week_capacity")
    private Integer secondWeekCapacity;

    /**
     * 实际裁剪日
     */
    @Column(name = "actual_cutting_date")
    private LocalDate actualCuttingDate;

    /**
     * 齐料日
     */
    @Column(name = "material_ready_date")
    private LocalDate materialReadyDate;

    /**
     * 放料日
     */
    @Column(name = "material_release_date")
    private LocalDate materialReleaseDate;

    /**
     * 投产日
     */
    @Column(name = "production_start_date")
    private LocalDate productionStartDate;

    /**
     * 加工单价
     */
    @Column(name = "unit_price", precision = 18, scale = 8)
    private BigDecimal unitPrice;

    /**
     * 单价币种
     */
    @Column(name = "currency", length = 20)
    private String currency;

    /**
     * 总成本
     */
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    /**
     * 合同ID
     */
    @Column(name = "contract_id")
    private Long contractId;

    /**
     * 合同编号
     */
    @Column(name = "contract_no", length = 50)
    private String contractNo;

    /**
     * 合同状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "contract_status", nullable = false)
    private ProductionScheduleContractStatus contractStatus = ProductionScheduleContractStatus.PENDING;

    /**
     * 核料状态
     */

    @Enumerated(EnumType.STRING)
    @Column(name = "material_remainder_status", nullable = false)
    private ProductionScheduleMaterialRemainderStatus materialRemainderStatus = ProductionScheduleMaterialRemainderStatus.PENDING;

    /**
     * 是否完成
     */
    @Column(name = "is_completed", nullable = false, columnDefinition = "boolean default false")
    private boolean isCompleted = false;

    /**
     * 创建排产记录
     *
     * @param plan    生产计划
     * @param factory 工厂
     * @return 排产记录
     */
    public static ProductionSchedule create(ProductionPlan plan, Factory factory) {
        var schedule = new ProductionSchedule();
        schedule.plan = plan;
        schedule.bulkOrderId = plan.getBulkOrderId();
        schedule.customer = plan.getCustomer();
        schedule.factory = factory;
        schedule.setItems(new ArrayList<>());
        return schedule;
    }

    public ProductionSchedule setItems(List<ProductionScheduleItem> items) {
        this.items.clear();
        this.items.addAll(items);
        this.items.forEach(item -> item.setSchedule(this));
        this.tidy();
        return this;
    }

    public Optional<ProductionScheduleItem> findItem(Long itemId) {
        return this.items.stream()
            .filter(item -> Objects.equals(item.getId(), itemId))
            .findFirst();
    }

    public ProductionScheduleItem createNewItem() {
        var item = new ProductionScheduleItem();
        item.setSchedule(this);
        this.items.add(item);
        return item;
    }

    public ProductionSchedule withPlan(ProductionPlan plan) {
        this.plan = plan;
        this.bulkOrderId = plan.getBulkOrderId();
        this.customer = plan.getCustomer();
        return this;
    }

    public ProductionSchedule withFactory(Factory factory) {
        this.factory = factory;
        return this;
    }

    public ProductionSchedule withDeliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
        return this;
    }

    public ProductionSchedule withUnitPrice(BigDecimal unitPrice, String currency) {
        this.unitPrice = unitPrice;
        this.currency = currency;
        this.tidy();
        return this;
    }

    public ProductionSchedule withActualCuttingDate(LocalDate actualCuttingDate) {
        this.actualCuttingDate = actualCuttingDate;
        return this;
    }

    public ProductionSchedule withFirstWeekCapacity(Integer firstWeekCapacity) {
        this.firstWeekCapacity = firstWeekCapacity;
        return this;
    }

    public ProductionSchedule withSecondWeekCapacity(Integer secondWeekCapacity) {
        this.secondWeekCapacity = secondWeekCapacity;
        return this;
    }

    public ProductionSchedule withMaterialReadyDate(LocalDate materialReadyDate) {
        this.materialReadyDate = materialReadyDate;
        return this;
    }

    public ProductionSchedule withMaterialReleaseDate(LocalDate materialReleaseDate) {
        this.materialReleaseDate = materialReleaseDate;
        return this;
    }

    public ProductionSchedule withProductionStartDate(LocalDate productionStartDate) {
        this.productionStartDate = productionStartDate;
        return this;
    }

    public void signupContract(Long contractId, String contractNo, ProductionScheduleContractStatus status) {
        this.contractId = contractId;
        this.contractNo = contractNo;
        this.contractStatus = status;
    }

    public void releaseContract() {
        this.contractId = null;
        this.contractNo = null;
        this.contractStatus = ProductionScheduleContractStatus.PENDING;
    }

    public void completeProduction() {
        this.isCompleted = true;
        this.materialRemainderStatus = ProductionScheduleMaterialRemainderStatus.PENDING;
    }

    public void pendingProduction() {
        this.isCompleted = false;
        this.materialRemainderStatus = ProductionScheduleMaterialRemainderStatus.PENDING;
    }

    public ProductionSchedule withMaterialRemainderStatus(ProductionScheduleMaterialRemainderStatus materialRemainderStatus) {
        this.materialRemainderStatus = materialRemainderStatus != null ? materialRemainderStatus : ProductionScheduleMaterialRemainderStatus.PENDING;
        return this;
    }

    private void tidy() {
        this.quantity = this.items.stream()
            .mapToInt(ProductionScheduleItem::getQuantity)
            .sum();
        if (this.unitPrice == null || this.quantity == 0) {
            this.totalAmount = BigDecimal.ZERO;
            return;
        }
        this.totalAmount = this.unitPrice.multiply(BigDecimal.valueOf(this.quantity))
            .setScale(DomainConstants.DECIMAL_SCALE, java.math.RoundingMode.HALF_UP);
    }
}
