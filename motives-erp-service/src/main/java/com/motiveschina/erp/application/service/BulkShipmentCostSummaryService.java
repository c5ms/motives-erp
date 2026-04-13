package com.motiveschina.erp.application.service;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.application.common.SystemConstants;
import com.motiveschina.erp.application.converter.BulkShipmentCostSummaryConverter;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostSummaryDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostSummaryItemDto;
import com.motiveschina.erp.application.model.query.BulkShipmentCostSummaryQuery;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostDetail;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostRepository;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostStatus;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummary;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummaryCompanyCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummaryCompanyCost.CostType;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummaryItem;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummaryRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BulkShipmentCostSummaryService {

    private final BulkShipmentCostSummaryRepository summaryRepository;
    private final BulkShipmentCostRepository costRepository;
    private final BulkShipmentRepository shipmentRepository;
    private final BulkShipmentCostSummaryConverter converter;

    @Transactional(readOnly = true)
    public Optional<BulkShipmentCostSummaryDto> getSummary(Long costId) {
        return summaryRepository.findByShipmentCostId(costId)
            .map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<BulkShipmentCostSummaryItemDto> query(BulkShipmentCostSummaryQuery query, Pageable pageable) {
        var spec = Specifications.query(BulkShipmentCost.class)
            .and(query.getCustomerId() != null,
                (root, q, b) -> b.equal(root.get("customer").get("id"), query.getCustomerId()))
            .and(query.getStyleId() != null,
                (root, q, b) -> b.equal(root.get("style").get("id"), query.getStyleId()))
            .and(query.getSubmitDateStart() != null,
                (root, q, b) -> b.greaterThanOrEqualTo(root.get("updateAt"), query.getSubmitDateStart().atStartOfDay()))
            .and(query.getSubmitDateEnd() != null,
                (root, q, b) -> b.lessThan(root.get("updateAt"), query.getSubmitDateEnd().plusDays(1).atStartOfDay()))
            .and((root, q, b) -> b.equal(root.get("status"), BulkShipmentCostStatus.EFFECTIVE))
            .getSpec();

        var costPage = costRepository.findAll(spec, pageable);
        var costIds = costPage.getContent().stream()
            .map(BulkShipmentCost::getId)
            .toList();

        if (costIds.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, costPage.getTotalElements());
        }

        var summaries = summaryRepository.findAllById(
            costIds.stream()
                .map(cid -> summaryRepository.findByShipmentCostId(cid))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(BulkShipmentCostSummary::getId)
                .toList()
        );

        var costMap = costPage.getContent().stream()
            .collect(Collectors.toMap(BulkShipmentCost::getId, c -> c));

        var allItems = summaries.stream()
            .flatMap(s -> s.getItems().stream())
            .map(item -> toItemDto(item, costMap.get(item.getSummary().getShipmentCost().getId())))
            .toList();

        if (StringUtils.isNotBlank(query.getInvoiceNo())) {
            allItems = allItems.stream()
                .filter(item -> item.getInvoiceNo() != null && item.getInvoiceNo().contains(query.getInvoiceNo()))
                .toList();
        }

        if (StringUtils.isNotBlank(query.getOrderPo())) {
            allItems = allItems.stream()
                .filter(item -> item.getOrderPo() != null && item.getOrderPo().contains(query.getOrderPo()))
                .toList();
        }

        return new PageImpl<>(allItems, pageable, costPage.getTotalElements());
    }

    private BulkShipmentCostSummaryItemDto toItemDto(BulkShipmentCostSummaryItem item, BulkShipmentCost cost) {
        if (item == null) return null;

        var dto = new BulkShipmentCostSummaryItemDto();
        dto.setId(item.getId());

        if (cost != null) {
            dto.setCostId(cost.getId());
            dto.setCostNo(cost.getNo() != null ? cost.getNo().toString() : null);
            dto.setCustomerId(cost.getCustomer() != null ? cost.getCustomer().getId() : null);
            dto.setCustomerShortName(cost.getCustomer() != null ? cost.getCustomer().getShortName() : null);
            dto.setStyleId(cost.getStyle() != null ? cost.getStyle().getId() : null);
            dto.setStyleNo(cost.getStyle() != null ? cost.getStyle().getStyleNo() : null);

            var totalShipQty = cost.getTotalShipQuantity() != null && cost.getTotalShipQuantity() > 0 
                ? cost.getTotalShipQuantity() : 1;
            var taxPerItem = cost.getTaxCostUsd() != null 
                ? cost.getTaxCostUsd().divide(BigDecimal.valueOf(totalShipQty), 2, BigDecimal.ROUND_HALF_UP) 
                : BigDecimal.ZERO;
            var otherPerItem = cost.getOtherCost() != null 
                ? cost.getOtherCost().divide(BigDecimal.valueOf(totalShipQty), 2, BigDecimal.ROUND_HALF_UP) 
                : BigDecimal.ZERO;
            var forexPerItem = cost.getForeignExchangeAmount() != null 
                ? cost.getForeignExchangeAmount().divide(BigDecimal.valueOf(totalShipQty), 2, BigDecimal.ROUND_HALF_UP) 
                : BigDecimal.ZERO;

            dto.setTaxCostUsd(taxPerItem);
            dto.setOtherCostUsd(otherPerItem);
            dto.setForeignExchangeAmountUsd(forexPerItem);

            var itemTotalCost = item.getTotalUsdCost() != null ? item.getTotalUsdCost() : BigDecimal.ZERO;
            dto.setProfitUsd(forexPerItem.subtract(itemTotalCost).subtract(taxPerItem).subtract(otherPerItem));

            if (forexPerItem.compareTo(BigDecimal.ZERO) > 0) {
                dto.setProfitRate(dto.getProfitUsd()
                    .divide(forexPerItem, 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, BigDecimal.ROUND_HALF_UP));
            } else {
                dto.setProfitRate(BigDecimal.ZERO);
            }
        }

        dto.setShipmentId(item.getShipment() != null ? item.getShipment().getId() : null);
        dto.setInvoiceNo(item.getInvoiceNo());
        dto.setOrderPo(item.getOrderPo());
        dto.setShipDate(item.getShipDate());
        dto.setShipQuantity(item.getShipQuantity());
        dto.setExchangeRate(item.getExchangeRate());
        dto.setFabricCostUsd(item.getFabricCostUsd());
        dto.setAccessoryCostUsd(item.getAccessoryCostUsd());
        dto.setFabricCostRmb(item.getFabricCostRmb());
        dto.setAccessoryCostRmb(item.getAccessoryCostRmb());
        dto.setProcessingCostUsd(item.getProcessingCostUsd());
        dto.setProcessingCostRmb(item.getProcessingCostRmb());
        dto.setProcessingCostWithTaxRmb(item.getProcessingCostWithTaxRmb());
        dto.setTotalUsdCost(item.getTotalUsdCost());
        dto.setTotalRmbCost(item.getTotalRmbCost());

        if (item.getShipment() != null) {
            dto.setEmlHead(item.getShipment().getEmlHead() != null 
                ? item.getShipment().getEmlHead().getEmlNo() : null);
            if (item.getShipment().getProductionSchedule() != null 
                && item.getShipment().getProductionSchedule().getFactory() != null) {
                var factory = item.getShipment().getProductionSchedule().getFactory();
                dto.setFactoryName(factory.getShortName() != null ? factory.getShortName() : factory.getName());
            }
        }

        var firstCompanyCost = item.getCompanyCosts().stream().findFirst();
        if (firstCompanyCost.isPresent()) {
            dto.setCompanyName(firstCompanyCost.get().getCompanyName());
        }

        var shippingCostUsd = BigDecimal.ZERO;
        if (cost != null && cost.getShippingCostDetails() != null) {
            shippingCostUsd = cost.getShippingCostDetails().stream()
                .filter(d -> d.getBulkShipment() != null 
                    && item.getShipment() != null 
                    && d.getBulkShipment().getId().equals(item.getShipment().getId()))
                .map(d -> d.getShippingCostUsd() != null ? d.getShippingCostUsd() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        dto.setShippingCostUsd(shippingCostUsd);

        dto.setCompanyCosts(item.getCompanyCosts().stream()
            .map(converter::toCompanyCostDto)
            .toList());

        return dto;
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipmentCostSummaryDto generateSummary(BulkShipmentCost cost) {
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

        return converter.toDto(summary);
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