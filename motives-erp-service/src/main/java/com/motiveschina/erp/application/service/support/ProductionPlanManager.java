package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.order.SalesOrder;
import com.motiveschina.erp.domain.order.SalesOrderItem;
import com.motiveschina.erp.domain.order.SalesOrderItemType;
import com.motiveschina.erp.domain.plan.production.ProductionPlan;
import com.motiveschina.erp.domain.plan.production.ProductionPlanRepository;
import com.motiveschina.erp.domain.plan.production.ProductionRequirement;
import com.motiveschina.erp.domain.plan.production.ProductionRequirementType;
import com.motiveschina.erp.domain.plan.production.ProductionSchedule;
import com.motiveschina.erp.domain.production.ProductionOrder;
import com.motiveschina.erp.domain.production.ProductionOrderDetail;
import com.motiveschina.erp.domain.production.ProductionOrderItem;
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

    /**
     * 为订单执行计划生成排产申请
     * <p>
     * 为执行计划下的每个订单生成对应的生产计划。
     *
     * @param order 销售订单
     */
    public void planFor(SalesOrder order) {
        if (!order.isEffective()) {
            return;
        }
        var newItems = getRequestItems(order);
        var plan = productionPlanRepository.findByOrderId(order.getId())
            .orElseGet(() -> ProductionPlan.empty().forSalesOrder(order.getCustomer(), order.getStyleNo(), order.getId()));
        plan.mergeItems(newItems);
        productionPlanRepository.save(plan);
    }

    /**
     * 从销售订单中提取生产需求
     *
     * @param order 销售订单
     * @return 生产需求列表
     */
    private List<ProductionRequirement> getRequestItems(SalesOrder order) {
        var items = new ArrayList<ProductionRequirement>();
        for (SalesOrderItem orderItem : order.getItems()) {
            var requirementType = toProductionRequirementType(orderItem.getType());
            if (requirementType == null) {
                continue;
            }
            var requirement = ProductionRequirement.of(requirementType, orderItem.getTotalQuantity())
                .forSalesOrder(orderItem.getId());
            items.add(requirement);
        }
        return items;
    }

    /**
     * 将销售订单项类型转换为生产需求类型
     *
     * @param orderItemType 销售订单项类型
     * @return 生产需求类型，如果不支持则返回 null
     */
    private ProductionRequirementType toProductionRequirementType(@NonNull SalesOrderItemType orderItemType) {
        return switch (orderItemType) {
            case PRODUCT -> ProductionRequirementType.BULK_PRODUCT;
            case SAMPLE -> ProductionRequirementType.BULK_SAMPLE;
            case DEMO -> ProductionRequirementType.DEVELOP_SAMPLE;
        };
    }

    /**
     * 排产完成
     *
     * @param planId 生产计划ID
     */
    public void completeSchedule(Long planId) {
        var plan = productionPlanRepository.findById(planId)
            .orElseThrow(() -> new IllegalArgumentException("生产计划不存在"));
        plan.completeSchedule();
        productionPlanRepository.save(plan);
    }

    /**
     * 生产完成
     *
     * @param planId 生产计划ID
     */
    public void completeProduction(Long planId) {
        var plan = productionPlanRepository.findById(planId)
            .orElseThrow(() -> new IllegalArgumentException("生产计划不存在"));
        plan.completeProduction();
        productionPlanRepository.save(plan);
    }

    /**
     * 使用加工单完成排产
     * <p>
     * 当加工单提交生效后，根据加工单的明细对生产需求进行排产。
     *
     * @param productionOrder 加工单
     */
    public void schedule(ProductionOrder productionOrder) {
        for (ProductionOrderItem orderItem : productionOrder.getItems()) {
            var plan = productionPlanRepository.require(orderItem.getProductionPlanId());
            for (ProductionOrderDetail orderDetail : orderItem.getDetails()) {
                var requirement = findRequirement(plan, orderDetail.getProductionRequirementId());
                if (requirement != null) {
                    var schedule = ProductionSchedule.productionOrder(
                        requirement,
                        productionOrder.getId(),
                        orderItem.getId(),
                        orderDetail.getId(),
                        orderDetail.getQuantity()
                    );
                    requirement.schedule(schedule);
                }
            }
            plan.tidyQty();
            productionPlanRepository.save(plan);
        }
    }


    /**
     * 撤销加工单的排产
     * <p>
     * 当加工单作废时，根据加工单的明细撤销对应的排产记录。
     *
     * @param productionOrder 加工单
     */
    public void unschedule(ProductionOrder productionOrder) {
        for (ProductionOrderItem orderItem : productionOrder.getItems()) {
            var plan = productionPlanRepository.require(orderItem.getProductionPlanId());
            for (ProductionOrderDetail orderDetail : orderItem.getDetails()) {
                plan.removeSchedule(
                    orderDetail.getProductionRequirementId(),
                    productionOrder.getId(),
                    orderItem.getId(),
                    orderDetail.getId()
                );
            }
            plan.tidyQty();
            productionPlanRepository.save(plan);
        }
    }

    /**
     * 在生产计划中查找指定的生产需求
     *
     * @param plan               生产计划
     * @param requirementId      生产需求ID
     * @return 生产需求，如果不存在则返回 null
     */
    private ProductionRequirement findRequirement(ProductionPlan plan, Long requirementId) {
        return plan.getItems().stream()
            .filter(item -> item.getId().equals(requirementId))
            .findFirst()
            .orElse(null);
    }
}
