package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.order.SalesOrder;
import com.motiveschina.erp.domain.order.SalesOrderItem;
import com.motiveschina.erp.domain.order.SalesOrderItemType;
import com.motiveschina.erp.domain.order.SalesOrderRepository;
import com.motiveschina.erp.domain.plan.production.*;
import com.motiveschina.erp.domain.production.ProductionContract;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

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
    private final SalesOrderRepository salesOrderRepository;

    /**
     * 为大货订单生产排产计划
     *
     * @param order 大货订单
     */
    public void planFor(SalesOrder order) {
        if (!order.isEffective()) {
            return;
        }
        var items = new ArrayList<ProductionPlanItem>();
        for (SalesOrderItem orderItem : order.getItems()) {
            var requirementType = switch (orderItem.getType()){
                case PRODUCT -> ProductionPlanItemType.BULK_PRODUCT;
                case SAMPLE -> ProductionPlanItemType.BULK_SAMPLE;
                case DEMO -> ProductionPlanItemType.DEVELOP_SAMPLE;
            };

            var orderQuantity = orderItem.getTotalQuantity();
            if (orderQuantity == null || orderQuantity <= 0) {
                continue;
            }

            var requirement = ProductionPlanItem.of(requirementType, orderQuantity)
                .forSalesOrder(orderItem.getId());
            items.add(requirement);
        }
        var plan = productionPlanRepository.findBySalesOrderId(order.getId()).orElseGet(ProductionPlan::create);
        plan.forSalesOrder(order.getCustomer(), order.getStyleNo(), order.getId());
        plan.mergeItems(items);
        plan.pendingSchedule();
        productionPlanRepository.save(plan);

        order.pendingSchedule();
        salesOrderRepository.save(order);
    }


    /**
     * 签订合同
     *
     * @param contract 加工合同
     */
    public void contract(ProductionContract contract) {
        if (contract.getItems() == null || contract.getItems().isEmpty()) {
            return;
        }
        var contractId = contract.getId();
        var contractNo = contract.getNo() != null ? contract.getNo().toString() : null;
        for (var item : contract.getItems()) {
            var scheduleId = item.getScheduleId();
            if (scheduleId == null) {
                continue;
            }
            var schedule = productionScheduleRepository.require(scheduleId);
            if (schedule.getContracted()) {
                continue;
            }
            schedule.signContract(contractId, contractNo);
            productionScheduleRepository.save(schedule);

        }
    }

    /**
     * 撤销合同
     *
     * @param contract 加工合同
     */
    public void revokeContract(ProductionContract contract) {
        if (contract.getItems() == null || contract.getItems().isEmpty()) {
            return;
        }
        for (var item : contract.getItems()) {
            var scheduleId = item.getScheduleId();
            if (scheduleId == null) {
                continue;
            }
            var schedule = productionScheduleRepository.require(scheduleId);
            if (!schedule.getId().equals(item.getScheduleId())) {
                continue;
            }
            schedule.releaseContract();
            productionScheduleRepository.save(schedule);
        }
    }

    /**
     * 完成排产
     *
     * @param plan 生产计划
     */
    public void completeSchedule(ProductionPlan plan) {
        plan.completeSchedule();
        productionPlanRepository.save(plan);

        var order = salesOrderRepository.require(plan.getSalesOrderId());
        order.completeSchedule();
        salesOrderRepository.save(order);
    }

    /**
     * 继续排产
     *
     * @param plan 生产计划
     */
    public void pendingSchedule(ProductionPlan plan) {
        plan.pendingSchedule();
        productionPlanRepository.save(plan);

        var order = salesOrderRepository.require(plan.getSalesOrderId());
        order.pendingSchedule();
        salesOrderRepository.save(order);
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
    public void revokeSchedule(ProductionSchedule schedule) {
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
    public void revokeReport(ProductionReport report) {
        var plan = report.getPlan();
        productionReportRepository.delete(report);
        var allReports = productionReportRepository.findByPlanId(plan.getId());
        plan.updateProductionProgress(allReports);
        productionPlanRepository.save(plan);
    }

}
