package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 生产日报项目
 * <p>
 * 记录日报中每个排产项目的生产数量。
 */
@Entity
@Table(name = "production_daily_report_item")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionReportItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 生产日报
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false)
    private ProductionReport report;

    /**
     * 生产计划项目
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_item_id", nullable = false)
    private ProductionPlanItem planItem;

    /**
     * 销售订单明细ID
     */
    @Column(name = "sales_order_item_id", nullable = false)
    private Long salesOrderItemId;

    /**
     * 生产数量
     */
    @Column(name = "quantity", nullable = false)
    private Integer quantity = 0;

    /**
     * B品（残次品）数量
     */
    @Column(name = "defective_quantity")
    private Integer defectiveQuantity = 0;

    /**
     * 创建日报项目
     *
     * @param planItem 生产计划项目
     * @param quantity 生产数量
     * @return 日报项目
     */
    public static ProductionReportItem create(ProductionPlanItem planItem, Integer quantity) {
        var item = new ProductionReportItem();
        item.planItem = planItem;
        item.salesOrderItemId = planItem.getSalesOrderItemId();
        item.quantity = quantity != null ? quantity : 0;
        item.defectiveQuantity = 0;
        return item;
    }

    /**
     * 设置生产数量
     *
     * @param quantity 生产数量
     * @return 日报项目
     */
    public ProductionReportItem withQuantity(Integer quantity) {
        this.quantity = quantity != null ? quantity : 0;
        return this;
    }

    /**
     * 设置B品（残次品）数量
     *
     * @param defectiveQuantity B品数量
     * @return 日报项目
     */
    public ProductionReportItem withDefectiveQuantity(Integer defectiveQuantity) {
        this.defectiveQuantity = defectiveQuantity != null ? defectiveQuantity : 0;
        return this;
    }

}
