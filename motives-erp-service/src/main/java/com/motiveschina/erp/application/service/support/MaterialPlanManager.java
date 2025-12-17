package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.order.SalesOrder;
import com.motiveschina.erp.domain.order.SalesOrderItem;
import com.motiveschina.erp.domain.order.SalesOrderMaterial;
import com.motiveschina.erp.domain.order.SalesOrderMaterialRepository;
import com.motiveschina.erp.domain.plan.material.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class MaterialPlanManager {

    private final MaterialRepository materialRepository;
    private final MaterialPlanRepository materialPlanRepository;
    private final SalesOrderMaterialRepository salesOrderMaterialRepository;

    public MaterialPlan generateFor(SalesOrderMaterial soMaterial, SalesOrder order) {
        var material = materialRepository.require(soMaterial.getMaterialId());
        var customer = soMaterial.getPlan().getCustomer();
        var specification = MaterialSpecification.of(soMaterial.getSpecification(), soMaterial.getComposition(), soMaterial.getWidth(), soMaterial.getGramWeight());

        var plan = materialPlanRepository
            .findBySalesOrderIdAndSalesOrderMaterialId(order.getId(), soMaterial.getId())
            .orElseGet(() -> MaterialPlan.of(material, specification));

        var requirements = order.getItems().stream()
            .map(item -> createRequirement(soMaterial, item))
            .filter(MaterialRequirement::isActive)
            .toList();

        plan.forSalesOrder(order.getId(), soMaterial.getId(), customer, soMaterial.getStyleNo());
        plan.mergeRequirements(requirements);
        plan.tidy();

        if (plan.isEmpty()) {
            materialPlanRepository.delete(plan);
        }else{
            materialPlanRepository.save(plan);
        }

        return plan;
    }

    public void purchaseFor(Long planId, Long requirementId, BigDecimal quantity, Long purchaseOrderId, Long purchaseOrderItemId) {
        var plan = materialPlanRepository.require(planId);
        var fulfillment = MaterialFulfillment.purchase(purchaseOrderId, purchaseOrderItemId, quantity);
        plan.addFulfillment(requirementId, fulfillment);
        materialPlanRepository.save(plan);

        ServiceUtils.publishServiceEvent(MaterialFulfilledEvent.of(fulfillment));

        if (plan.getType() == MaterialPlanType.SALES_ORDER) {
            var plans = materialPlanRepository.findBySalesOrderMaterialId(plan.getSalesOrderMaterialId());
            var soMaterial = salesOrderMaterialRepository.require(plan.getSalesOrderMaterialId());
            soMaterial.updateProgress(plans);
            salesOrderMaterialRepository.save(soMaterial);
        }
    }


    private MaterialRequirement createRequirement(SalesOrderMaterial soMaterial, SalesOrderItem item) {
        if (!soMaterial.isReadyForMrp()) {
            return MaterialRequirement.empty();
        }
        var order = item.getSalesOrder();
        var customer = order.getCustomer();
        var material = materialRepository.require(soMaterial.getMaterialId());
        var demandQty = MaterialQuantity.ofDemand(soMaterial.calculateDemandQty(item));
        var materialColor = soMaterial.getMaterialColorBy(item).orElse(null);
        var materialSize = soMaterial.getMaterialSizeBy(item).orElse(null);
        return MaterialRequirement
            .of(material, demandQty, materialColor, materialSize)
            .forSalesOrder(order.getId(), item.getId())
            .forCustomerStyle(customer, order.getStyleNo());
    }


}
