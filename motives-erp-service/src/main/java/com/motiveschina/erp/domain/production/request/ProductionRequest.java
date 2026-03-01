package com.motiveschina.erp.domain.production.request;

import com.motiveschina.erp.domain.production.report.ProductionReport;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;


@Entity
@Table(name = "production_request")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionRequest extends AbstractDomainRoot {

    /**
     * 大货订单
     */
    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    /**
     * 汇总数量
     */
    @Embedded
    private ProductionRequestQuantity quantity = ProductionRequestQuantity.empty();

    /**
     * 客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 款式
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    /**
     * 是否排产完成
     */
    @Column(name = "schedule_completed")
    private Boolean scheduleCompleted = false;

    /**
     * 是否生产完成
     */
    @Column(name = "production_completed")
    private Boolean productionCompleted = false;

    /**
     * 总费用
     */
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    public static ProductionRequest create() {
        var plan = new ProductionRequest();
        plan.scheduleCompleted = false;
        plan.productionCompleted = false;
        return plan;
    }

    public ProductionRequest forBulkOrder(Customer customer, Style style, Long bulkOrderId) {
        this.bulkOrderId = bulkOrderId;
        this.customer = customer;
        this.style = style;
        return this;
    }

    public void completeSchedule() {
        this.scheduleCompleted = true;
    }

    public ProductionRequest pendingSchedule() {
        this.scheduleCompleted = false;
        return this;
    }

    public void completeProduction() {
        this.productionCompleted = true;
    }

    public void pendingProduction() {
        this.productionCompleted = false;
    }

    public void updateScheduleProgress(List<ProductionSchedule> schedules, Integer totalDemand) {
        if (schedules == null) {
            schedules = List.of();
        }

        // 直接从排产记录计算总排产数量
        var totalScheduled = schedules.stream()
            .mapToInt(schedule -> schedule.getQuantity() != null ? schedule.getQuantity() : 0)
            .sum();

        this.quantity = ProductionRequestQuantity.of(
            totalDemand != null ? totalDemand : 0,
            totalScheduled,
            this.quantity.getProduced()
        );

        var totalAmount = schedules.stream()
            .map(ProductionSchedule::getProductionAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalAmount = totalAmount.setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }

    public void updateProductionProgress(List<ProductionReport> reports, Integer totalDemand) {
        if (reports == null || reports.isEmpty()) {
            this.quantity = ProductionRequestQuantity.of(
                totalDemand != null ? totalDemand : 0,
                this.quantity.getScheduled(),
                0
            );
            return;
        }

        var totalOfflineQuantity = reports.stream()
            .mapToInt(report -> report.getOfflineQuantity() != null ? report.getOfflineQuantity() : 0)
            .sum();

        this.quantity = ProductionRequestQuantity.of(
            totalDemand != null ? totalDemand : 0,
            this.quantity.getScheduled(),
            totalOfflineQuantity
        );
    }

}
