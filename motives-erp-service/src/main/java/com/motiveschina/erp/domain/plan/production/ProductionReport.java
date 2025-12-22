package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 生产日报
 * <p>
 * 记录每日的生产进度，用于跟踪生产计划的执行情况。
 * 日报和排产不直接发生关系，但日报会记录对应的排产信息以便统计查询。
 */
@Entity
@Table(name = "production_daily_report")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionReport extends AbstractDomainRoot {

    /**
     * 日报日期
     */
    @Column(name = "report_date", nullable = false)
    private LocalDate reportDate;

    /**
     * 生产计划
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private ProductionPlan plan;

    /**
     * 销售订单ID
     */
    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    /**
     * 合同ID
     */
    @Column(name = "contract_id")
    private Long contractId;

    /**
     * 客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    /**
     * 工厂（用于统计查询）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id", nullable = false)
    private Factory factory;

    /**
     * 款号
     */
    @Column(name = "style_no", nullable = false, length = 50)
    private String styleNo;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 总生产数量
     */
    @Column(name = "quantity", nullable = false)
    private Integer quantity = 0;

    /**
     * 总B品（残次品）数量
     */
    @Column(name = "defective_quantity")
    private Integer defectiveQuantity = 0;

    /**
     * 日报项目列表
     */
    @OneToMany(mappedBy = "report", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionReportItem> items = new ArrayList<>();

    /**
     * 创建生产日报
     *
     * @param reportDate 日报日期
     * @param plan       生产计划
     * @param factory    工厂
     * @return 生产日报
     */
    public static ProductionReport create(LocalDate reportDate, ProductionPlan plan, Factory factory) {
        var report = new ProductionReport();
        report.reportDate = reportDate;
        report.plan = plan;
        report.salesOrderId = plan.getSalesOrderId();
        report.customer = plan.getCustomer();
        report.factory = factory;
        report.styleNo = plan.getStyleNo();
        report.items = new ArrayList<>();
        return report;
    }

    /**
     * 设置日报日期
     *
     * @param reportDate 日报日期
     * @return 生产日报
     */
    public ProductionReport withReportDate(LocalDate reportDate) {
        this.reportDate = reportDate;
        return this;
    }

    /**
     * 设置备注
     *
     * @param remark 备注
     * @return 生产日报
     */
    public ProductionReport withRemark(String remark) {
        this.remark = remark;
        return this;
    }

    /**
     * 设置日报项目列表
     *
     * @param items 日报项目列表
     */
    public void setItems(List<ProductionReportItem> items) {
        this.items.clear();
        if (items != null) {
            this.items.addAll(items);
            this.items.forEach(item -> item.setReport(this));
        }
        this.tidyQuantity();
    }

    /**
     * 计算总数量
     */
    private void tidyQuantity() {
        this.quantity = this.items.stream()
            .mapToInt(item -> item.getQuantity() != null ? item.getQuantity() : 0)
            .sum();
        this.defectiveQuantity = this.items.stream()
            .mapToInt(item -> item.getDefectiveQuantity() != null ? item.getDefectiveQuantity() : 0)
            .sum();
    }

}
