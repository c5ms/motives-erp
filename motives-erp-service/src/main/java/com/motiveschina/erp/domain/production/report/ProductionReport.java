package com.motiveschina.erp.domain.production.report;

import com.motiveschina.erp.domain.production.request.ProductionRequest;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDate;

/**
 * 生产日报
 * <p>
 * 记录每日的生产进度，用于跟踪生产需求的执行情况。
 * 日报和排产不直接发生关系，但日报会记录对应的排产信息以便统计查询。
 */
@Entity
@Table(name = "production_report")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionReport extends AbstractDomainRoot {

    /**
     * 日报日期
     */
    @Column(name = "report_date")
    private LocalDate reportDate;

    /**
     * 生产需求
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id")
    private ProductionRequest plan;

    /**
     * 排产
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    private ProductionSchedule schedule;

    /**
     * 大货订单ID
     */
    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    /**
     * 合同ID
     */
    @Column(name = "contract_id")
    private Long contractId;

    /**
     * 客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    /**
     * 工厂（用于统计查询）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    /**
     * 颜色
     */
    @Column(name = "color", length = 50)
    private String color;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 放料日期
     */
    @Column(name = "material_release_date")
    private LocalDate materialReleaseDate;

    /**
     * 投产日期
     */
    @Column(name = "production_start_date")
    private LocalDate productionStartDate;

    /**
     * 生产班组
     */
    @Column(name = "production_team", length = 50)
    private String productionTeam;

    /**
     * 在册人数
     */
    @Column(name = "registered_count")
    private Integer registeredCount = 0;

    /**
     * 出勤人数
     */
    @Column(name = "attendance_count")
    private Integer attendanceCount = 0;

    /**
     * 裁剪数量
     */
    @Column(name = "cutting_quantity")
    private Integer cuttingQuantity = 0;

    /**
     * 上线数量
     */
    @Column(name = "online_quantity")
    private Integer onlineQuantity = 0;

    /**
     * 下线数量
     */
    @Column(name = "offline_quantity")
    private Integer offlineQuantity = 0;

    /**
     * 整熨数量
     */
    @Column(name = "ironing_quantity")
    private Integer ironingQuantity = 0;

    /**
     * 包装数量
     */
    @Column(name = "packaging_quantity")
    private Integer packagingQuantity = 0;

    /**
     * 创建生产日报
     *
     * @param reportDate 日报日期
     * @param plan       生产需求
     * @param factory    工厂
     * @param schedule
     * @return 生产日报
     */
    public static ProductionReport create(LocalDate reportDate, ProductionRequest plan, Factory factory, ProductionSchedule schedule) {
        var report = new ProductionReport();
        report.reportDate = reportDate;
        report.plan = plan;
        report.bulkOrderId = plan.getBulkOrderId();
        report.customer = plan.getCustomer();
        report.factory = factory;
        report.schedule = schedule;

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
     * 款号
     */
    public ProductionReport withStyle(Style style) {
        this.style = style;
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
     * 设置放料日期
     *
     * @param materialReleaseDate 放料日期
     * @return 生产日报
     */
    public ProductionReport withMaterialReleaseDate(LocalDate materialReleaseDate) {
        this.materialReleaseDate = materialReleaseDate;
        return this;
    }

    /**
     * 设置投产日期
     *
     * @param productionStartDate 投产日期
     * @return 生产日报
     */
    public ProductionReport withProductionStartDate(LocalDate productionStartDate) {
        this.productionStartDate = productionStartDate;
        return this;
    }

    /**
     * 设置生产班组
     *
     * @param productionTeam 生产班组
     * @return 生产日报
     */
    public ProductionReport withProductionTeam(String productionTeam) {
        this.productionTeam = productionTeam;
        return this;
    }

    /**
     * 设置在册人数
     *
     * @param registeredCount 在册人数
     * @return 生产日报
     */
    public ProductionReport withRegisteredCount(Integer registeredCount) {
        this.registeredCount = registeredCount;
        return this;
    }

    /**
     * 设置出勤人数
     *
     * @param attendanceCount 出勤人数
     * @return 生产日报
     */
    public ProductionReport withAttendanceCount(Integer attendanceCount) {
        this.attendanceCount = attendanceCount;
        return this;
    }

    /**
     * 设置裁剪数量
     *
     * @param cuttingQuantity 裁剪数量
     * @return 生产日报
     */
    public ProductionReport withCuttingQuantity(Integer cuttingQuantity) {
        this.cuttingQuantity = cuttingQuantity;
        return this;
    }

    /**
     * 设置上线数量
     *
     * @param onlineQuantity 上线数量
     * @return 生产日报
     */
    public ProductionReport withOnlineQuantity(Integer onlineQuantity) {
        this.onlineQuantity = onlineQuantity;
        return this;
    }

    /**
     * 设置下线数量
     *
     * @param offlineQuantity 下线数量
     * @return 生产日报
     */
    public ProductionReport withOfflineQuantity(Integer offlineQuantity) {
        this.offlineQuantity = offlineQuantity;
        return this;
    }

    /**
     * 设置整熨数量
     *
     * @param ironingQuantity 整熨数量
     * @return 生产日报
     */
    public ProductionReport withIroningQuantity(Integer ironingQuantity) {
        this.ironingQuantity = ironingQuantity;
        return this;
    }

    /**
     * 设置颜色
     *
     * @param color 颜色
     * @return 生产日报
     */
    public ProductionReport withColor(String color) {
        this.color = color;
        return this;
    }

    /**
     * 设置包装数量
     *
     * @param packagingQuantity 包装数量
     * @return 生产日报
     */
    public ProductionReport withPackagingQuantity(Integer packagingQuantity) {
        this.packagingQuantity = packagingQuantity;
        return this;
    }

    /**
     * 设置排产
     *
     * @param schedule 排产
     * @return 生产日报
     */
    public ProductionReport withSchedule(ProductionSchedule schedule) {
        this.schedule = schedule;
        return this;
    }


}
