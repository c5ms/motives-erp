package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.order.SalesOrder;
import com.motiveschina.erp.domain.order.SalesOrderItem;
import com.motiveschina.erp.domain.order.SalesOrderMaterial;
import com.motiveschina.erp.domain.plan.material.MaterialSpecification;
import com.motiveschina.erp.domain.plan.materialv2.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MaterialPlanManagerV2 {

    private final MaterialRepository materialRepository;
    private final MaterialPlanRepositoryV2 materialPlanRepositoryV2;
    private final MaterialScheduleRepository materialScheduleRepository;

    public void planFor(SalesOrderMaterial soMaterial, List<SalesOrder> orders) {
        orders.stream()
            .filter(SalesOrder::isEffective)
            .forEach(order -> planFor(soMaterial, order));
    }

    private MaterialPlanV2 planFor(SalesOrderMaterial soMaterial, SalesOrder order) {
        var material = materialRepository.require(soMaterial.getMaterialId());
        var customer = soMaterial.getPlan().getCustomer();

        var plan = materialPlanRepositoryV2
            .findBySalesOrderIdAndSalesOrderMaterialId(order.getId(), soMaterial.getId())
            .orElseGet(() -> MaterialPlanV2.create(material));

        var items = order.getItems().stream()
            .map(item -> createPlanItem(soMaterial, item))
            .filter(item -> item != null && item.getQuantity().getDemandQty().compareTo(BigDecimal.ZERO) > 0)
            .toList();

        plan.withSalesOrder(order.getId(), soMaterial.getId(), customer, soMaterial.getStyleNo());
        plan.mergeItems(items);
        materialPlanRepositoryV2.save(plan);

        if (plan.isEmpty()) {
            materialPlanRepositoryV2.delete(plan);
        }

        return plan;
    }

    private MaterialPlanItem createPlanItem(SalesOrderMaterial soMaterial, SalesOrderItem salesOrderItem) {
        if (!soMaterial.isReadyForMrp()) {
            return null;
        }
        var orderQuantity = salesOrderItem.getTotalQuantity();
        if (orderQuantity == null || orderQuantity <= 0) {
            return null;
        }
        var materialColor = soMaterial.getMaterialColorBy(salesOrderItem).orElse(null);
        var materialSize = soMaterial.getMaterialSizeBy(salesOrderItem).orElse(null);
        var materialConsumption = soMaterial.getConsumptionBy(salesOrderItem);
        var materialLossRate = soMaterial.getLossRate() != null ? soMaterial.getLossRate() : BigDecimal.ZERO;
        var materialConfig = MaterialConfig.of(materialColor, materialSize, materialConsumption, materialLossRate);
        var demandQty = calculateDemandQuantity(orderQuantity, materialConsumption, materialLossRate);
        if (demandQty.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        return MaterialPlanItem.of(demandQty, materialConfig).forSalesOrder(salesOrderItem.getId());
    }

    public void schedule(MaterialSchedule schedule) {
        materialScheduleRepository.save(schedule);
        var plan = schedule.getPlan();
        var allSchedules = materialScheduleRepository.findByPlanId(plan.getId());
        plan.updateScheduleProgress(allSchedules);
        materialPlanRepositoryV2.save(plan);
    }

    public void revokeSchedule(MaterialSchedule schedule) {
        var plan = schedule.getPlan();
        materialScheduleRepository.delete(schedule);
        var allSchedules = materialScheduleRepository.findByPlanId(plan.getId());
        plan.updateScheduleProgress(allSchedules);
        materialPlanRepositoryV2.save(plan);
    }

    private BigDecimal calculateDemandQuantity(Integer orderQuantity, BigDecimal consumption, BigDecimal lossRate) {
        if (consumption == null || consumption.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        var lossRateDecimal = lossRate != null ? lossRate.divide(BigDecimal.valueOf(100), RoundingMode.HALF_UP) : BigDecimal.ZERO;
        var baseQty = BigDecimal.valueOf(orderQuantity).multiply(consumption);
        var lossQty = BigDecimal.valueOf(orderQuantity).multiply(consumption).multiply(lossRateDecimal);
        return baseQty.add(lossQty);
    }

}
