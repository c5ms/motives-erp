package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import com.motiveschina.erp.domain.shared.model.ContractAmount;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "production_schedule")
@Getter
@Setter
@FieldNameConstants
public class ProductionSchedule extends AbstractDomainRoot {

    /**
     * 大货订单
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    /**
     * 排产工厂
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    /**
     * 客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 款式（从大货订单带出并持久化）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    /**
     * 总排产数量
     */
    @Column(name = "schedule_qty")
    private Integer quantity = 0;

    /**
     * 已出运数量
     */
    @Column(name = "delivered_qty")
    private Integer deliveredQty = 0;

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
     * 加工费金额
     */
    @Column(name = "production_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal productionAmount;

    /**
     * 附加费用
     */
    @Column(name = "extra_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal extraAmount = BigDecimal.ZERO;

    /**
     * 关联加工合同
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id")
    private ProductionContract contract;

    /**
     * 排产状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ProductionScheduleStatus status = ProductionScheduleStatus.CONTRACT_PENDING;

    /**
     * 核料状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "stock_status")
    private CompleteStatus stockStatus = CompleteStatus.PENDING;

    /**
     * 合同金额 含税总额/不含税总额/税额
     */
    @Embedded
    private ContractAmount contractAmount = ContractAmount.empty();

    /**
     * 附加费用
     */
    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionContractFee> fees = new ArrayList<>();

    /**
     * 是否 生产完成
     */
    @Column(name = "is_completed", columnDefinition = "boolean default false")
    private Boolean isCompleted = false;

    /**
     * 是否 出运完成
     */
    @Column(name = "is_delivered", columnDefinition = "boolean default false")
    private Boolean isDelivered = false;

    /**
     * 创建排产记录
     *
     * @param bulkOrder 大货订单
     * @param factory   工厂
     * @param quantity  加工数量
     * @return 排产记录
     */
    public static ProductionSchedule create(BulkOrder bulkOrder, Factory factory, Integer quantity) {
        var schedule = new ProductionSchedule();
        schedule.setBulkOrder(bulkOrder);
        schedule.setCustomer(bulkOrder.getCustomer());
        schedule.setStyle(bulkOrder.getStyle());
        schedule.setFactory(factory);
        schedule.setQuantity(quantity);
        return schedule;
    }

    public void clearContract() {
        this.contract = null;
        this.fees.clear();
    }

    @PrePersist
    @PreUpdate
    public void tidy() {
        if (this.unitPrice == null || this.quantity == null || this.quantity == 0) {
            this.setProductionAmount(BigDecimal.ZERO);
            this.setExtraAmount(BigDecimal.ZERO);
            return;
        }

        var productionAmount = this.unitPrice.multiply(BigDecimal.valueOf(this.quantity))
            .setScale(DomainConstants.DECIMAL_SCALE, java.math.RoundingMode.HALF_UP);
        var extraAmount = this.fees != null ? this.fees.stream()
            .map(ProductionContractFee::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(DomainConstants.DECIMAL_SCALE, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO;

        this.setProductionAmount(productionAmount);
        this.setExtraAmount(extraAmount);

        this.status = ProductionScheduleStatus.CONTRACT_PENDING;
        this.contractAmount = ContractAmount.empty();

        if (null != this.contract) {
            var taxRate = this.getContract().getTaxRate();
            var totalAmountWithTax = this.productionAmount.add(this.extraAmount);
            var contractAmount = ContractAmount.create(totalAmountWithTax, taxRate);
            var scheduleStatus = switch (this.contract.getStatus()) {
                case DRAFT, REVOKED -> ProductionScheduleStatus.CONTRACT_DRAFT;
                case EFFECTIVE -> ProductionScheduleStatus.CONTRACT_EFFECTIVE;
            };

            this.setContractAmount(contractAmount);
            this.setStatus(scheduleStatus);
        }
    }

    public void removeFee(Long feeId) {
        this.fees.removeIf(fee -> fee.hasTheSameId(feeId));
        this.tidy();
    }
}
