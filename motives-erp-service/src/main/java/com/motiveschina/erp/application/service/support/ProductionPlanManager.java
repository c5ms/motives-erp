package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.order.SalesOrder;
import com.motiveschina.erp.domain.order.SalesOrderItem;
import com.motiveschina.erp.domain.order.SalesOrderItemType;
import com.motiveschina.erp.domain.order.SalesOrderScheduleStatus;
import com.motiveschina.erp.domain.order.SalesOrderRepository;
import com.motiveschina.erp.domain.plan.production.*;
import com.motiveschina.erp.domain.production.ProductionContract;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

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
    private final SalesOrderRepository salesOrderRepository;

    /**
     * 为大货订单生产排产计划
     *
     * @param order 大货订单
     */
    @Transactional(rollbackFor = Exception.class)
    public void planFor(SalesOrder order) {
        if (!order.isEffective()) {
            return;
        }
        var newItems = getRequestItems(order);
        var plan = productionPlanRepository.findBySalesOrderId(order.getId())
            .orElseGet(() -> ProductionPlan.empty().forSalesOrder(order.getCustomer(), order.getStyleNo(), order.getId()));
        plan.mergeItems(newItems);
        productionPlanRepository.save(plan);
        order.setScheduleStatus(SalesOrderScheduleStatus.IN_PROGRESS);
        salesOrderRepository.save(order);
    }

    private List<ProductionPlanItem> getRequestItems(SalesOrder order) {
        var items = new ArrayList<ProductionPlanItem>();
        for (SalesOrderItem orderItem : order.getItems()) {
            var requirementType = toProductionPlanItemType(orderItem.getType());
            if (requirementType == null) {
                continue;
            }

            var orderQuantity = orderItem.getTotalQuantity();
            if (orderQuantity == null || orderQuantity <= 0) {
                continue;
            }

            var requirement = ProductionPlanItem.of(requirementType, orderQuantity)
                .forSalesOrder(orderItem.getId());
            items.add(requirement);
        }
        return items;
    }

    private ProductionPlanItemType toProductionPlanItemType(@NonNull SalesOrderItemType orderItemType) {
        return switch (orderItemType) {
            case PRODUCT -> ProductionPlanItemType.BULK_PRODUCT;
            case SAMPLE -> ProductionPlanItemType.BULK_SAMPLE;
            case DEMO -> ProductionPlanItemType.DEVELOP_SAMPLE;
        };
    }

    /**
     * 执行合同，激活排产计划
     *
     * @param contract 加工合同
     */
    @Transactional(rollbackFor = Exception.class)
    public void execute(ProductionContract contract) {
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
            try {
                var schedule = productionScheduleRepository.require(scheduleId);
                if (schedule.getContracted()) {
                    continue;
                }
                schedule.signContract(contractId, contractNo);
                productionScheduleRepository.save(schedule);
            } catch (Exception e) {
                log.warn("排产计划不存在: {}", scheduleId, e);
            }
        }
    }

    /**
     * 撤销合同，解除排产计划的合同关系
     *
     * @param contract 加工合同
     */
    @Transactional(rollbackFor = Exception.class)
    public void revoke(ProductionContract contract) {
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
    @Transactional(rollbackFor = Exception.class)
    public void completeSchedule(ProductionPlan plan) {
        plan.completeSchedule();
        productionPlanRepository.save(plan);
        updateOrderScheduleStatus(plan.getSalesOrderId(), SalesOrderScheduleStatus.COMPLETED);
    }

    /**
     * 继续排产
     *
     * @param plan 生产计划
     */
    @Transactional(rollbackFor = Exception.class)
    public void unCompleteSchedule(ProductionPlan plan) {
        plan.unCompleteSchedule();
        productionPlanRepository.save(plan);
        updateOrderScheduleStatus(plan.getSalesOrderId(), SalesOrderScheduleStatus.IN_PROGRESS);
    }

    /**
     * 完成生产
     *
     * @param plan 生产计划
     */
    @Transactional(rollbackFor = Exception.class)
    public void completeProduction(ProductionPlan plan) {
        plan.completeProduction();
        productionPlanRepository.save(plan);
    }

    /**
     * 继续生产
     *
     * @param plan 生产计划
     */
    @Transactional(rollbackFor = Exception.class)
    public void unCompleteProduction(ProductionPlan plan) {
        plan.unCompleteProduction();
        productionPlanRepository.save(plan);
    }

    private void updateOrderScheduleStatus(Long salesOrderId, SalesOrderScheduleStatus status) {
        if (salesOrderId == null) {
            return;
        }
        salesOrderRepository.findById(salesOrderId).ifPresent(order -> {
            order.setScheduleStatus(status);
            salesOrderRepository.save(order);
        });
    }

}
