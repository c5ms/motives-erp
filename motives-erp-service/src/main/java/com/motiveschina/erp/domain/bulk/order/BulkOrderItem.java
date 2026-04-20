package com.motiveschina.erp.domain.bulk.order;


import com.motiveschina.erp.domain.production.schedule.ProductionScheduleItem;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Table(name = "bulk_order_item")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkOrderItem extends AbstractDomainRoot {

    // 订单主信息
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    // 尺码
    @Column(name = "size", length = 50)
    private String size;

    // 颜色
    @Column(name = "color", length = 100)
    private String color;

    // 总数量
    @Column(name = "total_quantity")
    private Integer totalQuantity;

    // 订单数量
    @Column(name = "original_quantity")
    private Integer originalQuantity;

    // 加裁数量
    @Column(name = "additional_quantity")
    private Integer additionalQuantity;

    // 加裁率
    @Column(name = "additional_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal additionalRate = BigDecimal.ZERO;

    // 是否样品
    @Column(name = "is_sample")
    private Boolean isSample = false;

    // 样品类型
    @Column(name = "sample_type", length = 50)
    private String sampleType;

    // 是否收费
    @Column(name = "is_charge")
    private Boolean isCharge = true;

    // 交货日期
    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    // 备注
    @Column(name = "remark", length = 100)
    private String remark;

    // 已排产数量（SKU维度）
    @Column(name = "scheduled_qty")
    private Integer scheduledQty = 0;

    // 未排产数量（SKU维度）
    @Column(name = "unscheduled_qty")
    private Integer unscheduledQty = 0;

    public void tidy() {
        this.additionalQuantity = this.additionalQuantity == null ? 0 : this.additionalQuantity;
        this.totalQuantity = this.originalQuantity + this.additionalQuantity;
        this.additionalRate = BigDecimal.valueOf(this.additionalQuantity)
            .divide(BigDecimal.valueOf(this.originalQuantity), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100));
    }

    /**
     * 汇总该 SKU 在所有排产明细中的数量
     */
    public void updateScheduleProgress(List<ProductionScheduleItem> items) {
        this.scheduledQty = items.stream()
            .filter(item -> item.getBulkOrderItem() != null 
                && item.getBulkOrderItem().getId().equals(this.getId()))
            .mapToInt(item -> item.getScheduleQty() != null ? item.getScheduleQty() : 0)
            .sum();
        this.unscheduledQty = this.totalQuantity - this.scheduledQty;
    }

}
