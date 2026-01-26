package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.production.plan.ProductionPlan;
import com.motiveschina.erp.domain.production.plan.ProductionPlanRepository;
import com.motiveschina.erp.domain.production.report.ProductionReport;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.plan.ProductionSchedule;
import com.motiveschina.erp.domain.production.plan.ProductionScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 生产计划管理器
 * <p>
 * 负责在大货物料清单生效后自动生成对应的排产申请。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductionPlanManager {

    private final ProductionPlanRepository productionPlanRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionReportRepository productionReportRepository;
    private final BulkOrderRepository bulkOrderRepository;

    /**
     * 为大货订单生产排产计划
     *
     * @param order 大货订单
     */
    public void planFor(BulkOrder order) {
        if (!order.isEffective()) {
            return;
        }
        
        // 计算订单总数量
        var totalDemand = order.getItems().stream()
            .mapToInt(item -> item.getTotalQuantity() != null ? item.getTotalQuantity() : 0)
            .sum();

        var plan = productionPlanRepository.findByBulkOrderId(order.getId())
            .orElseGet(ProductionPlan::create)
            .forBulkOrder(order.getCustomer(), order.getStyleNo(), order.getId())
            .pendingSchedule();

        var allSchedules = productionScheduleRepository.findByPlanId(plan.getId());
        plan.updateScheduleProgress(allSchedules, totalDemand);

        var allReports = productionReportRepository.findByPlanId(plan.getId());
        plan.updateProductionProgress(allReports, totalDemand);

        productionPlanRepository.save(plan);

        order.pendingSchedule();
        bulkOrderRepository.save(order);
    }

    /**
     * 完成排产
     *
     * @param plan 生产计划
     */
    public void completeSchedule(ProductionPlan plan) {
        plan.completeSchedule();
        productionPlanRepository.save(plan);

        var order = bulkOrderRepository.require(plan.getBulkOrderId());
        order.completeSchedule();
        bulkOrderRepository.save(order);
    }

    /**
     * 继续排产
     *
     * @param plan 生产计划
     */
    public void pendingSchedule(ProductionPlan plan) {
        plan.pendingSchedule();
        productionPlanRepository.save(plan);

        var order = bulkOrderRepository.require(plan.getBulkOrderId());
        order.pendingSchedule();
        bulkOrderRepository.save(order);
    }

    /**
     * 完成生产
     *
     * @param plan 生产计划
     */
    public void completeProduction(ProductionPlan plan) {
        plan.completeProduction();
        productionPlanRepository.save(plan);
    }

    /**
     * 继续生产
     *
     * @param plan 生产计划
     */
    public void pendingProduction(ProductionPlan plan) {
        plan.pendingProduction();
        productionPlanRepository.save(plan);
    }

    /**
     * 做排产计划
     *
     * @param schedule 排产记录
     */
    public void schedule(ProductionSchedule schedule) {
        productionScheduleRepository.save(schedule);
        var plan = schedule.getPlan();
        var order = bulkOrderRepository.require(plan.getBulkOrderId());
        var totalDemand = order.getItems().stream()
            .mapToInt(item -> item.getTotalQuantity() != null ? item.getTotalQuantity() : 0)
            .sum();
        var allSchedules = productionScheduleRepository.findByPlanId(plan.getId());
        plan.updateScheduleProgress(allSchedules, totalDemand);
        productionPlanRepository.save(plan);
    }

    /**
     * 撤销排产计划
     *
     * @param schedule 排产记录
     */
    public void deleteSchedule(ProductionSchedule schedule) {
        var plan = schedule.getPlan();
        productionScheduleRepository.delete(schedule);
        var order = bulkOrderRepository.require(plan.getBulkOrderId());
        var totalDemand = order.getItems().stream()
            .mapToInt(item -> item.getTotalQuantity() != null ? item.getTotalQuantity() : 0)
            .sum();
        var allSchedules = productionScheduleRepository.findByPlanId(plan.getId());
        plan.updateScheduleProgress(allSchedules, totalDemand);
        productionPlanRepository.save(plan);
    }

    /**
     * 做生产日报
     *
     * @param report 生产日报
     */
    public void report(ProductionReport report) {
        productionReportRepository.save(report);
        var plan = report.getPlan();
        var order = bulkOrderRepository.require(plan.getBulkOrderId());
        var totalDemand = order.getItems().stream()
            .mapToInt(item -> item.getTotalQuantity() != null ? item.getTotalQuantity() : 0)
            .sum();
        var allReports = productionReportRepository.findByPlanId(plan.getId());
        plan.updateProductionProgress(allReports, totalDemand);
        productionPlanRepository.save(plan);
    }

    /**
     * 撤销生产日报
     *
     * @param report 生产日报
     */
    public void deleteReport(ProductionReport report) {
        var plan = report.getPlan();
        productionReportRepository.delete(report);
        var order = bulkOrderRepository.require(plan.getBulkOrderId());
        var totalDemand = order.getItems().stream()
            .mapToInt(item -> item.getTotalQuantity() != null ? item.getTotalQuantity() : 0)
            .sum();
        var allReports = productionReportRepository.findByPlanId(plan.getId());
        plan.updateProductionProgress(allReports, totalDemand);
        productionPlanRepository.save(plan);
    }

}
