package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.production.plan.ProductionPlan;
import com.motiveschina.erp.domain.production.plan.ProductionPlanItem;
import com.motiveschina.erp.domain.production.plan.ProductionPlanItemType;
import com.motiveschina.erp.domain.production.plan.ProductionPlanRepository;
import com.motiveschina.erp.domain.production.report.ProductionReport;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.plan.ProductionSchedule;
import com.motiveschina.erp.domain.production.plan.ProductionScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

/**
 * 生产计划管理器
 * <p>
 * 负责在订单执行计划生效后自动生成对应的排产申请。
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
        var items = new ArrayList<ProductionPlanItem>();
        for (BulkOrderItem orderItem : order.getItems()) {
            var requirementType = switch (orderItem.getType()) {
                case PRODUCT -> ProductionPlanItemType.BULK_PRODUCT;
                case SAMPLE -> ProductionPlanItemType.BULK_SAMPLE;
                case DEMO -> ProductionPlanItemType.DEVELOP_SAMPLE;
            };

            var orderQuantity = orderItem.getTotalQuantity();
            if (orderQuantity == null || orderQuantity <= 0) {
                continue;
            }

            var requirement = ProductionPlanItem.of(requirementType, orderQuantity)
                .forBulkOrder(orderItem.getId());
            items.add(requirement);
        }
        var plan = productionPlanRepository.findByBulkOrderId(order.getId())
            .orElseGet(ProductionPlan::create)
            .forBulkOrder(order.getCustomer(), order.getStyleNo(), order.getId())
            .mergeItems(items)
            .pendingSchedule();

        var allSchedules = productionScheduleRepository.findByPlanId(plan.getId());
        plan.updateScheduleProgress(allSchedules);

        var allReports = productionReportRepository.findByPlanId(plan.getId());
        plan.updateProductionProgress(allReports);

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
        var allSchedules = productionScheduleRepository.findByPlanId(plan.getId());
        plan.updateScheduleProgress(allSchedules);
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
        var allSchedules = productionScheduleRepository.findByPlanId(plan.getId());
        plan.updateScheduleProgress(allSchedules);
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
        var allReports = productionReportRepository.findByPlanId(plan.getId());
        plan.updateProductionProgress(allReports);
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
        var allReports = productionReportRepository.findByPlanId(plan.getId());
        plan.updateProductionProgress(allReports);
        productionPlanRepository.save(plan);
    }

}
