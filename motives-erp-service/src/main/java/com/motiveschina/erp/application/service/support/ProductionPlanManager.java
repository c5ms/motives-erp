package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.order.SalesOrder;
import com.motiveschina.erp.domain.order.SalesOrderItem;
import com.motiveschina.erp.domain.order.SalesOrderItemType;
import com.motiveschina.erp.domain.plan.production.ProductionPlan;
import com.motiveschina.erp.domain.plan.production.ProductionPlanItem;
import com.motiveschina.erp.domain.plan.production.ProductionPlanItemType;
import com.motiveschina.erp.domain.plan.production.ProductionPlanRepository;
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
     * 为大货订单生产排产计划
     * @param order 大货订单
     */
    public void planFor(SalesOrder order) {
        if (!order.isEffective()) {
            return;
        }
        var newItems = getRequestItems(order);
        var plan = productionPlanRepository.findBySalesOrderId(order.getId())
            .orElseGet(() -> ProductionPlan.empty().forSalesOrder(order.getCustomer(), order.getStyleNo(), order.getId()));
        plan.mergeItems(newItems);
        productionPlanRepository.save(plan);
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


}
