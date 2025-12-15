package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.order.SalesOrder;
import com.motiveschina.erp.domain.order.SalesOrderItem;
import com.motiveschina.erp.domain.order.SalesOrderItemType;
import com.motiveschina.erp.domain.plan.delivery.DeliveryPlan;
import com.motiveschina.erp.domain.plan.delivery.DeliveryPlanRepository;
import com.motiveschina.erp.domain.plan.delivery.DeliveryRequirement;
import com.motiveschina.erp.domain.plan.delivery.DeliveryRequirementType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 出货计划管理器
 * <p>
 * 负责在订单执行计划生效后自动生成对应的出货申请。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeliveryPlanManager {

    private final DeliveryPlanRepository deliveryPlanRepository;

    /**
     * 为订单执行计划生成出货申请
     * <p>
     * 为执行计划下的每个订单生成对应的出货计划。
     *
     * @param order 销售订单
     */
    public void planFor(SalesOrder order) {
        if (!order.isEffective()) {
            return;
        }
        var newItems = getRequestItems(order);
        var plan = deliveryPlanRepository.findByOrderId(order.getId())
            .orElseGet(() -> DeliveryPlan.empty().forSalesOrder(order.getCustomer(), order.getStyleNo(), order.getId()));
        plan.mergeItems(newItems);
        deliveryPlanRepository.save(plan);
    }

    /**
     * 从销售订单中提取出货需求
     * <p>
     * 基于订单数量生成出货需求，待出货数量等于订单数量。
     *
     * @param order 销售订单
     * @return 出货需求列表
     */
    private List<DeliveryRequirement> getRequestItems(SalesOrder order) {
        var items = new ArrayList<DeliveryRequirement>();
        for (SalesOrderItem orderItem : order.getItems()) {
            var requirementType = toDeliveryRequirementType(orderItem.getType());
            if (requirementType == null) {
                continue;
            }

            var orderQuantity = orderItem.getTotalQuantity();
            if (orderQuantity == null || orderQuantity <= 0) {
                continue;
            }

            var requirement = DeliveryRequirement.of(requirementType, orderQuantity)
                .forSalesOrder(orderItem.getId());
            items.add(requirement);
        }
        return items;
    }

    /**
     * 将销售订单项类型转换为出货需求类型
     *
     * @param orderItemType 销售订单项类型
     * @return 出货需求类型，如果不支持则返回 null
     */
    private DeliveryRequirementType toDeliveryRequirementType(@NonNull SalesOrderItemType orderItemType) {
        return switch (orderItemType) {
            case PRODUCT -> DeliveryRequirementType.BULK_PRODUCT;
            case SAMPLE -> DeliveryRequirementType.BULK_SAMPLE;
            case DEMO -> DeliveryRequirementType.DEVELOP_SAMPLE;
        };
    }

    /**
     * 出运完成
     *
     * @param planId 出货计划ID
     */
    public void completeDelivery(Long planId) {
        var plan = deliveryPlanRepository.findById(planId)
            .orElseThrow(() -> new IllegalArgumentException("出货计划不存在"));
        plan.completeDelivery();
        deliveryPlanRepository.save(plan);
    }
}
