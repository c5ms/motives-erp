package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.CompleteStatus;
import com.motiveschina.erp.domain.core.model.ContractAmount;
import com.motiveschina.erp.domain.core.model.Region;
import com.motiveschina.erp.domain.customs.SasNptsEmlHead;
import com.motiveschina.erp.domain.production.report.ProductionReport;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.collections4.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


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
     * 排产数量
     */
    @Column(name = "schedule_qty")
    private Integer scheduleQty = 0;

    /**
     * 已出运数量
     *
     */
    @Column(name = "delivered_qty")
    private Integer deliveredQty = 0;

    /**
     * 已生产数量（包装数量累计）
     */
    @Column(name = "produced_qty")
    private Integer producedQty = 0;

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
     * <p>
     * 状态流转规则：
     * - DRAFT → EFFECTIVE：用户提交排产（submitSchedule）
     * - EFFECTIVE → CONTRACTED：合同生效后（在 tidy 中自动变更）
     * - CONTRACTED → EFFECTIVE：合同取消/失效后（在 tidy 中自动回退）
     * - * → TRANSFERRED：调厂审批通过后（transferSchedule）
     * - TRANSFERRED → EFFECTIVE：撤销调厂后（revokeScheduleTransfer）
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ProductionScheduleStatus status = ProductionScheduleStatus.DRAFT;

    /**
     * 生产地域：标记生产所在地，从 factory.isOversea 推断，用于查询筛选和统计报表
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "production_region", length = 20)
    private Region region = Region.DOMESTIC;

    /**
     * 核料状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "stock_status")
    private CompleteStatus stockStatus = CompleteStatus.PENDING;

    /**
     * 走货状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_status")
    private CompleteStatus deliveryStatus = CompleteStatus.PENDING;

    /**
     * 合同金额 含税总额/不含税总额/税额
     */
    @Embedded
    private ContractAmount contractAmount = ContractAmount.empty();

    /**
     * 附加费用
     */
    @OneToMany(mappedBy = "productionSchedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionContractFee> fees = new ArrayList<>();

    /**
     * 排产明细（针对订单条目的排产数量）
     */
    @OneToMany(mappedBy = "productionSchedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionScheduleItem> items = new ArrayList<>();

    /**
     * 加贸手册
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "eml_head_id")
    private SasNptsEmlHead emlHead;

    /**
     * 班组人数（用户备注字段）
     */
    @Column(name = "team_size")
    private Integer teamSize;

    /**
     * 班组产量（用户备注字段）
     */
    @Column(name = "team_output")
    private Integer teamOutput;

    /**
     * 人均产量（用户备注字段）
     */
    @Column(name = "per_capita_output")
    private Integer perCapitaOutput;

    /**
     * 创建空白排产记录（大货订单提交时自动创建）
     *
     * @param bulkOrder 大货订单
     * @return 排产记录
     */
    public static ProductionSchedule create(BulkOrder bulkOrder) {
        var schedule = new ProductionSchedule();
        schedule.setBulkOrder(bulkOrder);
        schedule.setCustomer(bulkOrder.getCustomer());
        schedule.setStyle(bulkOrder.getStyle());
        for (var orderItem : bulkOrder.getItems()) {
            var item = new ProductionScheduleItem();
            item.setProductionSchedule(schedule);
            item.setBulkOrderItem(orderItem);
            item.setScheduleQty(orderItem.getTotalQuantity() != null ? orderItem.getTotalQuantity() : 0);
            schedule.getItems().add(item);
        }
        return schedule;
    }

    public void clearContract() {
        this.contract = null;
        this.fees.clear();
    }

    @PrePersist
    @PreUpdate
    public void tidy() {

        if (CollectionUtils.isEmpty(this.items)) {
            this.scheduleQty = 0;
        } else {
            this.scheduleQty = this.items.stream()
                .mapToInt(i -> i.getScheduleQty() != null ? i.getScheduleQty() : 0)
                .sum();
        }

        if (this.unitPrice == null || this.scheduleQty == 0) {
            this.setProductionAmount(BigDecimal.ZERO);
            this.setExtraAmount(BigDecimal.ZERO);
        } else {
            var productionAmount = this.unitPrice.multiply(BigDecimal.valueOf(this.scheduleQty))
                .setScale(DomainConstants.DECIMAL_SCALE, java.math.RoundingMode.HALF_UP);
            var extraAmount = this.fees != null ? this.fees.stream()
                .map(ProductionContractFee::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(DomainConstants.DECIMAL_SCALE, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO;

            this.setProductionAmount(productionAmount);
            this.setExtraAmount(extraAmount);
        }

        if (this.status != ProductionScheduleStatus.TRANSFERRED) {
            if (this.status == ProductionScheduleStatus.EFFECTIVE
                && this.contract != null
                && this.contract.getStatus() == ProductionContractStatus.EFFECTIVE) {
                this.status = ProductionScheduleStatus.CONTRACTED;
                var taxRate = this.getContract().getTaxRate();
                var totalAmountWithTax = this.productionAmount.add(this.extraAmount);
                this.contractAmount = ContractAmount.create(totalAmountWithTax, taxRate);
            } else if (this.contract != null && this.contract.getStatus() == ProductionContractStatus.EFFECTIVE) {
                var taxRate = this.getContract().getTaxRate();
                var totalAmountWithTax = this.productionAmount.add(this.extraAmount);
                this.contractAmount = ContractAmount.create(totalAmountWithTax, taxRate);
            } else {
                this.contractAmount = ContractAmount.empty();
            }
        }
    }

    public void removeFee(Long feeId) {
        this.fees.removeIf(fee -> fee.hasTheSameId(feeId));
        this.tidy();
    }

    public void updateDeliveredQuantity() {
        if (CollectionUtils.isEmpty(this.items)) {
            this.deliveredQty = 0;
        } else {
            this.deliveredQty = this.items.stream()
                .mapToInt(item -> item.getDeliveredQty() != null ? item.getDeliveredQty() : 0)
                .sum();
        }
    }

    public void addItem(ProductionScheduleItem item) {
        if (!this.items.contains(item)) {
            this.items.add(item);
            item.setProductionSchedule(this);
        }
    }

    public void removeItem(Long itemId) {
        this.items.removeIf(item -> item.hasTheSameId(itemId));
        this.tidy();
    }

    public Optional<ProductionScheduleItem> findItemByBulkOrderItemId(Long bulkOrderItemId) {
        return this.items.stream()
            .filter(item -> item.getBulkOrderItem() != null
                            && item.getBulkOrderItem().getId().equals(bulkOrderItemId))
            .findFirst();
    }

    public void removeItemByBulkOrderItemId(Long bulkOrderItemId) {
        this.items.removeIf(item -> item.getBulkOrderItem() != null
                                    && item.getBulkOrderItem().getId().equals(bulkOrderItemId));
    }

    /**
     * 更新已生产数量（根据生产日报累计包装数量）
     *
     * @param reports 生产日报列表
     */
    public void updateProducedQuantity(List<ProductionReport> reports) {
        this.producedQty = reports.stream()
            .mapToInt(ProductionReport::getPackagingQuantity)
            .sum();
    }
}
