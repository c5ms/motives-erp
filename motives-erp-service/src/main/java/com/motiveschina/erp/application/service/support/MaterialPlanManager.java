package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.order.SalesOrder;
import com.motiveschina.erp.domain.order.SalesOrderItem;
import com.motiveschina.erp.domain.order.SalesOrderMaterial;
import com.motiveschina.erp.domain.order.SalesOrderMaterialRepository;
import com.motiveschina.erp.domain.plan.material.*;
import com.motiveschina.erp.domain.plan.materialv2.MaterialConfig;
import com.motiveschina.erp.domain.plan.materialv2.MaterialQuantity;
import com.motiveschina.erp.domain.plan.material.MaterialSpecification;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseDetail;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseItem;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseOrder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MaterialPlanManager {

    private final MaterialRepository materialRepository;
    private final MaterialPlanRepository materialPlanRepository;
    private final SalesOrderMaterialRepository salesOrderMaterialRepository;
    private final MaterialFulfillmentRepository materialFulfillmentRepository;

    public List<MaterialPlan> generateFor(SalesOrderMaterial soMaterial, List<SalesOrder> orders) {
        return orders.stream()
            .filter(SalesOrder::isEffective)
            .map(order -> generateFor(soMaterial, order))
            .toList();
    }

    public void fulfill(MaterialPurchaseOrder purchaseOrder) {
        for (MaterialPurchaseItem purchaseItem : purchaseOrder.getItems()) {
            var plan = materialPlanRepository.require(purchaseItem.getMaterialPlanId());
            for (MaterialPurchaseDetail purchaseDetail : purchaseItem.getDetails()) {
                var fulfillment = MaterialFulfillment.purchase(
                    purchaseOrder.getId(),
                    purchaseItem.getId(),
                    purchaseDetail.getId(),
                    purchaseDetail.getQuantity()
                );
                plan.addFulfillment(purchaseDetail.getMaterialRequirementId(), fulfillment);
            }
            handlePlanFulfilled(plan);
        }
    }

    public void unfulfill(MaterialPurchaseOrder purchaseOrder) {
        for (MaterialPurchaseItem purchaseItem : purchaseOrder.getItems()) {
            var plan = materialPlanRepository.require(purchaseItem.getMaterialPlanId());
            for (MaterialPurchaseDetail purchaseDetail : purchaseItem.getDetails()) {
                plan.removeFulfillment(
                    purchaseDetail.getMaterialRequirementId(),
                    purchaseOrder.getId(),
                    purchaseItem.getId(),
                    purchaseDetail.getId()
                );
            }
            handlePlanFulfilled(plan);
        }
    }

    private void handlePlanFulfilled(MaterialPlan plan) {
        if (plan.getType() == MaterialPlanType.SALES_ORDER) {
            var plans = materialPlanRepository.findBySalesOrderMaterialId(plan.getSalesOrderMaterialId());
            var soMaterial = salesOrderMaterialRepository.require(plan.getSalesOrderMaterialId());
            soMaterial.updateProgress(plans);
            salesOrderMaterialRepository.save(soMaterial);
        }

        materialPlanRepository.save(plan);
    }

    private MaterialPlan generateFor(SalesOrderMaterial soMaterial, SalesOrder order) {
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
        plan.updateRequirements(requirements);
        materialPlanRepository.save(plan);

        if (plan.isEmpty()) {
            materialPlanRepository.delete(plan);
        }

        return plan;
    }

    private MaterialRequirement createRequirement(SalesOrderMaterial soMaterial, SalesOrderItem salesOrderItem) {
        if (!soMaterial.isReadyForMrp()) {
            return MaterialRequirement.empty();
        }
        var order = salesOrderItem.getSalesOrder();
        var customer = order.getCustomer();
        var material = materialRepository.require(soMaterial.getMaterialId());
        var materialColor = soMaterial.getMaterialColorBy(salesOrderItem).orElse(null);
        var materialSize = soMaterial.getMaterialSizeBy(salesOrderItem).orElse(null);
        var materialComposition = soMaterial.getConsumptionBy(salesOrderItem);
        var materialLossRate = soMaterial.getLossRate();
        var materialConfig = MaterialConfig.of(materialColor, materialSize, materialComposition, materialLossRate);
        var demandQty = calculateDemandQuantity(salesOrderItem, materialConfig);
        return MaterialRequirement
            .of(material, materialConfig, MaterialQuantity.ofDemand(demandQty))
            .forSalesOrder(order.getId(), salesOrderItem.getId())
            .forCustomerStyle(customer, order.getStyleNo());
    }

    private BigDecimal calculateDemandQuantity(SalesOrderItem item, MaterialConfig config) {
        var consumption = config.getMaterialConsumption();
        var lossRate = config.getMaterialLossRate().divide(BigDecimal.valueOf(100), RoundingMode.HALF_UP);

        // todo  不需要取整，保留小数
        return BigDecimal.ZERO
            .add(BigDecimal.valueOf(item.getTotalQuantity()).multiply(consumption))
            .add(BigDecimal.valueOf(item.getTotalQuantity()).multiply(lossRate))
            .divide(BigDecimal.ONE, 0, RoundingMode.UP);
    }

    public boolean hasAnyFulfills(SalesOrder order) {
        return materialPlanRepository.countBySalesOrderId(order.getId()) > 0;
    }

    public boolean hasAnyFulfills(SalesOrderMaterial soMaterial) {
        return materialFulfillmentRepository.countBySalesOrderMaterialId(soMaterial.getId()) > 0;
    }
}
