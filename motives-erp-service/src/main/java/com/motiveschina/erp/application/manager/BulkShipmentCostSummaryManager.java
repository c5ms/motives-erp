package com.motiveschina.erp.application.manager;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.application.common.SystemConstants;
import com.motiveschina.erp.application.converter.BulkShipmentCostSummaryConverter;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostSummaryDto;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostDetail;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummary;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummaryCompanyCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummaryCompanyCost.CostType;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummaryItem;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummaryRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class BulkShipmentCostSummaryManager {

    private final BulkShipmentCostSummaryRepository summaryRepository;
    private final BulkShipmentRepository shipmentRepository;

    @Transactional(rollbackFor = Exception.class)
    public void generateSummary(BulkShipmentCost cost) {
        AssertionUtils.must(cost != null, "成本单不能为空");

        var existing = summaryRepository.findByShipmentCostId(cost.getId());
        if (existing.isPresent()) {
            summaryRepository.delete(existing.get());
        }

        var summary = new BulkShipmentCostSummary();
        summary.setShipmentCost(cost);
        summary.setForeignExchangeAmount(cost.getForeignExchangeAmount() != null
            ? cost.getForeignExchangeAmount() : BigDecimal.ZERO);

        var shipments = shipmentRepository.findByShipmentCost_Id(cost.getId());

        Map<Long, List<BulkMaterialCost>> materialCostsByShipment = cost.getMaterialCosts().stream()
            .filter(mc -> mc.getBulkShipment() != null)
            .collect(Collectors.groupingBy(mc -> mc.getBulkShipment().getId()));

        Map<Long, List<BulkShipmentCostDetail>> shippingDetailsByShipment = cost.getShippingCostDetails().stream()
            .filter(d -> d.getBulkShipment() != null)
            .collect(Collectors.groupingBy(d -> d.getBulkShipment().getId()));

        for (var shipment : shipments) {
            var item = createSummaryItem(shipment, materialCostsByShipment, shippingDetailsByShipment);
            summary.addItem(item);
        }

        summary.calculateTotals();
        summaryRepository.save(summary);

    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSummary(Long costId) {
        summaryRepository.deleteByShipmentCostId(costId);
    }

    private BulkShipmentCostSummaryItem createSummaryItem(
        BulkShipment shipment,
        Map<Long, List<BulkMaterialCost>> materialCostsByShipment,
        Map<Long, List<BulkShipmentCostDetail>> shippingDetailsByShipment
    ) {
        var item = new BulkShipmentCostSummaryItem();
        item.setShipment(shipment);
        item.setInvoiceNo(shipment.getInvoiceNo());

        var order = shipment.getProductionSchedule() != null
            ? shipment.getProductionSchedule().getBulkOrder() : null;
        if (order != null) {
            var po = order.getPo() != null ? order.getPo().toString() : "";
            var poItem = order.getPoItem() != null ? order.getPoItem().toString() : "";
            item.setOrderPo(String.join("-", po, poItem).replaceAll("-+$", ""));
        }

        item.setShipDate(shipment.getShipDate());
        item.setShipQuantity(shipment.getShipQuantity());

        var materialCosts = materialCostsByShipment.getOrDefault(shipment.getId(), List.of());

        var fabricCostsUsd = materialCosts.stream()
            .filter(mc -> mc.getMaterialCategory() == MaterialCategory.FABRIC)
            .filter(mc -> !SystemConstants.isRmbCurrency(mc.getCurrency()))
            .map(mc -> mc.getConsumeAmountUsd() != null ? mc.getConsumeAmountUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        item.setFabricCostUsd(fabricCostsUsd);

        var fabricCostsRmb = materialCosts.stream()
            .filter(mc -> mc.getMaterialCategory() == MaterialCategory.FABRIC)
            .filter(mc -> SystemConstants.isRmbCurrency(mc.getCurrency()))
            .map(mc -> mc.getConsumeAmount() != null ? mc.getConsumeAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        item.setFabricCostRmb(fabricCostsRmb);

        var accessoryCostsUsd = materialCosts.stream()
            .filter(mc -> mc.getMaterialCategory() == MaterialCategory.ACCESSORY)
            .filter(mc -> !SystemConstants.isRmbCurrency(mc.getCurrency()))
            .map(mc -> mc.getConsumeAmountUsd() != null ? mc.getConsumeAmountUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        item.setAccessoryCostUsd(accessoryCostsUsd);

        var accessoryCostsRmb = materialCosts.stream()
            .filter(mc -> mc.getMaterialCategory() == MaterialCategory.ACCESSORY)
            .filter(mc -> SystemConstants.isRmbCurrency(mc.getCurrency()))
            .map(mc -> mc.getConsumeAmount() != null ? mc.getConsumeAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        item.setAccessoryCostRmb(accessoryCostsRmb);

        var processingCurrency = shipment.getProductionSchedule() != null
            ? shipment.getProductionSchedule().getCurrency() : null;

        if (!SystemConstants.isRmbCurrency(processingCurrency)) {
            item.setProcessingCostUsd(shipment.getProcessingCostUsd() != null
                ? shipment.getProcessingCostUsd() : BigDecimal.ZERO);
            item.setProcessingCostRmb(BigDecimal.ZERO);
            item.setProcessingCostWithTaxRmb(BigDecimal.ZERO);
        } else {
            item.setProcessingCostUsd(BigDecimal.ZERO);
            item.setProcessingCostRmb(shipment.getProcessingCost() != null
                ? shipment.getProcessingCost() : BigDecimal.ZERO);
            item.setProcessingCostWithTaxRmb(NumberUtil.mul(item.getProcessingCostRmb(),
                NumberUtil.add(BigDecimal.ONE, BigDecimal.valueOf(0.13))));
        }

        generateCompanyCosts(item, materialCosts, shipment);

        item.calculateTotals();

        return item;
    }

    private void generateCompanyCosts(
        BulkShipmentCostSummaryItem item,
        List<BulkMaterialCost> materialCosts,
        BulkShipment shipment
    ) {
        Map<Long, List<BulkMaterialCost>> byCompany = materialCosts.stream()
            .filter(mc -> mc.getCompany() != null)
            .collect(Collectors.groupingBy(mc -> mc.getCompany().getId()));

        for (var entry : byCompany.entrySet()) {
            var company = entry.getValue().stream()
                .findFirst()
                .map(BulkMaterialCost::getCompany)
                .orElse(null);
            if (company == null) continue;

            var companyName = company.getShortName() != null
                ? company.getShortName() : company.getName();

            var fabricCosts = entry.getValue().stream()
                .filter(mc -> mc.getMaterialCategory() == MaterialCategory.FABRIC)
                .toList();

            for (var mc : fabricCosts) {
                var cost = new BulkShipmentCostSummaryCompanyCost();
                cost.setCompany(company);
                cost.setCompanyName(companyName);
                cost.setCostType(CostType.FABRIC);
                cost.setAmount(mc.getConsumeAmount() != null ? mc.getConsumeAmount() : BigDecimal.ZERO);
                cost.setAmountUsd(mc.getConsumeAmountUsd() != null ? mc.getConsumeAmountUsd() : BigDecimal.ZERO);
                cost.setCurrency(mc.getCurrency());
                item.addCompanyCost(cost);
            }

            var accessoryCosts = entry.getValue().stream()
                .filter(mc -> mc.getMaterialCategory() == MaterialCategory.ACCESSORY)
                .toList();

            for (var mc : accessoryCosts) {
                var cost = new BulkShipmentCostSummaryCompanyCost();
                cost.setCompany(company);
                cost.setCompanyName(companyName);
                cost.setCostType(CostType.ACCESSORY);
                cost.setAmount(mc.getConsumeAmount() != null ? mc.getConsumeAmount() : BigDecimal.ZERO);
                cost.setAmountUsd(mc.getConsumeAmountUsd() != null ? mc.getConsumeAmountUsd() : BigDecimal.ZERO);
                cost.setCurrency(mc.getCurrency());
                item.addCompanyCost(cost);
            }
        }

        if (shipment.getSettlementCompany() != null && shipment.getProcessingCost() != null) {
            var company = shipment.getSettlementCompany();
            var companyName = company.getShortName() != null
                ? company.getShortName() : company.getName();
            var currency = shipment.getProductionSchedule() != null
                ? shipment.getProductionSchedule().getCurrency() : null;

            var cost = new BulkShipmentCostSummaryCompanyCost();
            cost.setCompany(company);
            cost.setCompanyName(companyName);
            cost.setCostType(CostType.PROCESSING);
            cost.setAmount(shipment.getProcessingCost());
            cost.setAmountUsd(shipment.getProcessingCostUsd() != null
                ? shipment.getProcessingCostUsd() : BigDecimal.ZERO);
            cost.setCurrency(currency);
            item.addCompanyCost(cost);
        }
    }
}
