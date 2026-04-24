package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.BulkShipmentCostSummaryConverter;
import com.motiveschina.erp.application.model.dto.BulkShipmentCompanyShippingCostDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostSummaryItemDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostSummaryQueryResultDto;
import com.motiveschina.erp.application.model.dto.CompanyDto;
import com.motiveschina.erp.application.model.dto.CurrencyExchangeRateDto;
import com.motiveschina.erp.application.model.query.BulkShipmentCostSummaryQuery;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCompanyCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCompanyCost.CostType;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCompanyCostRepository;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostStatus;
import com.motiveschina.erp.domain.bulk.cost.FeeTypeCate;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import com.motiveschina.erp.domain.shared.constants.Currency;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingDeptRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingUserRepository;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BulkShipmentCostSummaryService {

    private final BulkShipmentRepository shipmentRepository;
    private final BulkShipmentCompanyCostRepository companyCostRepository;
    private final BulkShipmentCostSummaryConverter converter;
    private final CompanyRepository companyRepository;
    private final DingUserRepository dingUserRepository;
    private final DingDeptRepository dingDeptRepository;

    @Transactional(readOnly = true)
    public List<BulkShipmentCostSummaryItemDto> getItemsByCostId(Long costId) {
        var shipments = shipmentRepository.findByShipmentCost_IdWithDetails(costId);
        var shipmentIds = shipments.stream()
            .map(BulkShipment::getId)
            .toList();

        var companyCosts = companyCostRepository.findByShipmentIdInWithDetails(shipmentIds);
        var companyCostMap = companyCosts.stream()
            .collect(Collectors.groupingBy(c -> c.getShipment().getId()));

        return shipments.stream()
            .map(s -> toItemDto(s, companyCostMap.getOrDefault(s.getId(), List.of())))
            .toList();
    }

    @Transactional(readOnly = true)
    public BulkShipmentCostSummaryQueryResultDto query(BulkShipmentCostSummaryQuery query, Pageable pageable) {
        var spec = Specifications.query(BulkShipment.class)
            .and(query.getCustomerId() != null,
                (root, q, b) -> b.equal(root.get("customer").get("id"), query.getCustomerId()))
            .and(query.getStyleId() != null,
                (root, q, b) -> b.equal(root.get("style").get("id"), query.getStyleId()))
            .and(query.getShipDateStart() != null,
                (root, q, b) -> b.greaterThanOrEqualTo(root.get("shipDate"), query.getShipDateStart()))
            .and(query.getShipDateEnd() != null,
                (root, q, b) -> b.lessThanOrEqualTo(root.get("shipDate"), query.getShipDateEnd()))
            .and((root, q, b) -> b.isNotNull(root.get("shipmentCost")))
            .and((root, q, b) -> b.equal(root.get("shipmentCost").get("status"), BulkShipmentCostStatus.EFFECTIVE))
            .and((root, q, b) -> b.equal(root.get("status"), BulkShipmentStatus.EFFECTIVE))
            .getSpec();

        var shipmentPage = shipmentRepository.findAll(spec, pageable);
        var shipmentIds = shipmentPage.getContent().stream()
            .map(BulkShipment::getId)
            .toList();

        var result = new BulkShipmentCostSummaryQueryResultDto();

        if (shipmentIds.isEmpty()) {
            result.setPage(new PageImpl<>(List.of(), pageable, shipmentPage.getTotalElements()));
            result.setCompanies(getAllCompanies());
            result.setTotalShipQuantity(0);
            result.setTotalMaterialCostUsd(BigDecimal.ZERO);
            result.setTotalProcessingCostUsd(BigDecimal.ZERO);
            result.setTotalShippingCostUsd(BigDecimal.ZERO);
            result.setTotalCostUsd(BigDecimal.ZERO);
            result.setTotalForeignExchange(BigDecimal.ZERO);
            result.setTotalProfit(BigDecimal.ZERO);
            return result;
        }

        var shipmentsWithDetails = shipmentRepository.findByIdsWithDetails(shipmentIds);
        var companyCosts = companyCostRepository.findByShipmentIdInWithDetails(shipmentIds);
        var companyCostMap = companyCosts.stream()
            .collect(Collectors.groupingBy(c -> c.getShipment().getId()));

        var allItems = shipmentsWithDetails.stream()
            .map(s -> toItemDto(s, companyCostMap.getOrDefault(s.getId(), List.of())))
            .toList();

        if (StringUtils.isNotBlank(query.getInvoiceNo())) {
            allItems = allItems.stream()
                .filter(item -> item.getInvoiceNo() != null && item.getInvoiceNo().contains(query.getInvoiceNo()))
                .toList();
        }

        if (StringUtils.isNotBlank(query.getCostNo())) {
            allItems = allItems.stream()
                .filter(item -> item.getCostNo() != null && item.getCostNo().contains(query.getCostNo()))
                .toList();
        }

        var totalShipQuantity = allItems.stream()
            .map(i -> i.getShipQuantity() != null ? i.getShipQuantity() : 0)
            .reduce(0, Integer::sum);
        var totalMaterialCostUsd = allItems.stream()
            .map(i -> i.getMaterialCostUsd() != null ? i.getMaterialCostUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        var totalProcessingCostUsd = allItems.stream()
            .map(i -> i.getProcessingCostUsd() != null ? i.getProcessingCostUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        var totalShippingCostUsd = allItems.stream()
            .map(i -> i.getShippingCostUsd() != null ? i.getShippingCostUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        var totalCostUsd = allItems.stream()
            .map(i -> i.getTotalCostUsd() != null ? i.getTotalCostUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        var totalForeignExchange = allItems.stream()
            .map(i -> i.getForeignExchangeAmountUsd() != null ? i.getForeignExchangeAmountUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        var totalProfit = allItems.stream()
            .map(i -> i.getProfitUsd() != null ? i.getProfitUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        result.setPage(new PageImpl<>(allItems, pageable, shipmentPage.getTotalElements()));
        result.setCompanies(getAllCompanies());
        result.setTotalShipQuantity(totalShipQuantity);
        result.setTotalMaterialCostUsd(totalMaterialCostUsd);
        result.setTotalProcessingCostUsd(totalProcessingCostUsd);
        result.setTotalShippingCostUsd(totalShippingCostUsd);
        result.setTotalCostUsd(totalCostUsd);
        result.setTotalForeignExchange(totalForeignExchange);
        result.setTotalProfit(totalProfit);
        return result;
    }

    private List<CompanyDto> getAllCompanies() {
        return companyRepository.findAll().stream()
            .sorted((a, b) -> {
                var orderA = a.getDisplayOrder() != null ? a.getDisplayOrder() : 0;
                var orderB = b.getDisplayOrder() != null ? b.getDisplayOrder() : 0;
                return Integer.compare(orderA, orderB);
            })
            .map(c -> {
                var dto = new CompanyDto();
                dto.setId(c.getId());
                dto.setName(c.getName());
                dto.setShortName(c.getShortName());
                dto.setDisplayOrder(c.getDisplayOrder());
                return dto;
            })
            .toList();
    }

    private BulkShipmentCostSummaryItemDto toItemDto(BulkShipment shipment, List<BulkShipmentCompanyCost> companyCosts) {
        if (shipment == null) return null;

        var dto = new BulkShipmentCostSummaryItemDto();
        dto.setShipmentId(shipment.getId());
        dto.setInvoiceNo(shipment.getInvoiceNo());
        dto.setShipDate(shipment.getShipDate());
        dto.setShipQuantity(shipment.getShipQuantity());

        if (shipment.getShipmentCost() != null) {
            var cost = shipment.getShipmentCost();
            dto.setShipmentCostId(cost.getId());
            dto.setCostId(cost.getId());
            dto.setCostNo(cost.getNo() != null ? cost.getNo().toString() : null);
            dto.setCostCreateBy(cost.getCreateBy());
            if (cost.getCreateBy() != null) {
                dingUserRepository.findById(cost.getCreateBy())
                    .ifPresent(user -> {
                        dto.setCostCreateByName(user.getName());
                        dingDeptRepository.findByDeptId(user.getDeptId())
                            .ifPresent(dept -> dto.setCostCreateByDeptName(dept.getName()));
                    });
            }
            if (cost.getExchangeRates() != null && !cost.getExchangeRates().isEmpty()) {
                dto.setExchangeRates(cost.getExchangeRates().stream()
                    .map(er -> {
                        var erDto = new CurrencyExchangeRateDto();
                        erDto.setCurrency(er.getCurrency());
                        erDto.setRate(er.getRate());
                        return erDto;
                    })
                    .toList());
            }
        }

        if (shipment.getCustomer() != null) {
            dto.setCustomerId(shipment.getCustomer().getId());
            dto.setCustomerShortName(shipment.getCustomer().getShortName());
        }

        if (shipment.getStyle() != null) {
            dto.setStyleId(shipment.getStyle().getId());
            dto.setStyleNo(shipment.getStyle().getStyleNo());
        }

        if (shipment.getEmlHead() != null) {
            dto.setEmlHead(shipment.getEmlHead().getEmlNo());
        }

        if (shipment.getProductionSchedule() != null
            && shipment.getProductionSchedule().getBulkOrder() != null) {
            var order = shipment.getProductionSchedule().getBulkOrder();
            dto.setOrderPo(order.getPo());
            if (order.getBudget() != null) {
                dto.setBudgetId(order.getBudget().getId());
                dto.setBudgetNo(order.getBudget().getNo() != null ? order.getBudget().getNo().toString() : null);
            }
        }

        if (shipment.getProductionSchedule() != null
            && shipment.getProductionSchedule().getContract() != null
            && shipment.getProductionSchedule().getContract().getProductionFactory() != null) {
            var factory = shipment.getProductionSchedule().getContract().getProductionFactory();
            dto.setFactoryName(factory.getShortName() != null ? factory.getShortName() : factory.getName());
        }

        if (shipment.getSettlementCompany() != null) {
            dto.setSettlementCompanyName(shipment.getSettlementCompany().getShortName() != null
                ? shipment.getSettlementCompany().getShortName()
                : shipment.getSettlementCompany().getName());
        }

        dto.setMaterialCostUsd(shipment.getMaterialCostUsd());
        dto.setProcessingCostUsd(shipment.getProcessingCostUsd());
        dto.setShippingCostUsd(shipment.getShippingCostUsd());
        dto.setTotalCostUsd(shipment.getTotalCostUsd());

        var fabricCostUsd = companyCosts.stream()
            .filter(c -> !Boolean.TRUE.equals(c.getIsOverseas()) 
                && !Currency.isRmb(c.getCurrency()) 
                && c.getCostType() == CostType.FABRIC)
            .map(c -> c.getAmountUsd() != null ? c.getAmountUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);
        dto.setFabricCostUsd(fabricCostUsd);

        var accessoryCostUsd = companyCosts.stream()
            .filter(c -> !Boolean.TRUE.equals(c.getIsOverseas()) 
                && !Currency.isRmb(c.getCurrency()) 
                && c.getCostType() == CostType.ACCESSORY)
            .map(c -> c.getAmountUsd() != null ? c.getAmountUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);
        dto.setAccessoryCostUsd(accessoryCostUsd);

        var domesticCostUsd = fabricCostUsd.add(accessoryCostUsd).setScale(2, RoundingMode.HALF_UP);
        dto.setDomesticCostUsd(domesticCostUsd);

        var fabricCostRmb = companyCosts.stream()
            .filter(c -> !Boolean.TRUE.equals(c.getIsOverseas()) 
                && Currency.isRmb(c.getCurrency()) 
                && c.getCostType() == CostType.FABRIC)
            .map(c -> c.getAmountRmbWithoutTax() != null ? c.getAmountRmbWithoutTax() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);
        dto.setFabricCostRmb(fabricCostRmb);

        var accessoryCostRmb = companyCosts.stream()
            .filter(c -> !Boolean.TRUE.equals(c.getIsOverseas()) 
                && Currency.isRmb(c.getCurrency()) 
                && c.getCostType() == CostType.ACCESSORY)
            .map(c -> c.getAmountRmbWithoutTax() != null ? c.getAmountRmbWithoutTax() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);
        dto.setAccessoryCostRmb(accessoryCostRmb);

        var processingCostRmbWithoutTax = companyCosts.stream()
            .filter(c -> !Boolean.TRUE.equals(c.getIsOverseas()) 
                && Currency.isRmb(c.getCurrency()) 
                && c.getCostType() == CostType.PROCESSING)
            .map(c -> c.getAmountRmbWithoutTax() != null ? c.getAmountRmbWithoutTax() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);
        dto.setProcessingCostRmbWithoutTax(processingCostRmbWithoutTax);

        var processingCostRmbWithTax = companyCosts.stream()
            .filter(c -> !Boolean.TRUE.equals(c.getIsOverseas()) 
                && Currency.isRmb(c.getCurrency()) 
                && c.getCostType() == CostType.PROCESSING)
            .map(c -> c.getAmountRmbWithTax() != null ? c.getAmountRmbWithTax() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);
        dto.setProcessingCostRmbWithTax(processingCostRmbWithTax);

        var portFeeRmb = companyCosts.stream()
            .filter(c -> c.getCostType() == CostType.SHIPPING
                && Currency.isRmb(c.getCurrency())
                && (c.getFeeTypeCate() == FeeTypeCate.启运港费用
                    || c.getFeeTypeCate() == FeeTypeCate.目的港费用))
            .map(c -> c.getAmount() != null ? c.getAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);
        dto.setPortFeeRmb(portFeeRmb);

        var transportFeeRmb = companyCosts.stream()
            .filter(c -> c.getCostType() == CostType.SHIPPING
                && Currency.isRmb(c.getCurrency())
                && c.getFeeTypeCate() == FeeTypeCate.运费)
            .map(c -> c.getAmount() != null ? c.getAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);
        dto.setTransportFeeRmb(transportFeeRmb);

        var domesticCostRmb = fabricCostRmb.add(accessoryCostRmb).add(processingCostRmbWithoutTax).setScale(2, RoundingMode.HALF_UP);
        dto.setDomesticCostRmb(domesticCostRmb);

        dto.setCommissionCost1Usd(shipment.getCommissionCost1Usd());
        dto.setCommissionCost2Usd(shipment.getCommissionCost2Usd());
        dto.setTaxCostUsd(shipment.getCustomsTaxAmountUsd());
        dto.setOtherCostUsd(shipment.getAllocatedOtherCostUsd());

        var forexUsd = shipment.getTotalAmount() != null ? shipment.getTotalAmount() : BigDecimal.ZERO;
        dto.setForeignExchangeAmountUsd(forexUsd.setScale(2, RoundingMode.HALF_UP));

        var companyCostsTotal = companyCosts.stream()
            .map(c -> c.getAmountUsd() != null ? c.getAmountUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);

        var commissionCost1 = shipment.getCommissionCost1Usd() != null ? shipment.getCommissionCost1Usd() : BigDecimal.ZERO;
        var commissionCost2 = shipment.getCommissionCost2Usd() != null ? shipment.getCommissionCost2Usd() : BigDecimal.ZERO;
        var taxCost = shipment.getCustomsTaxAmountUsd() != null ? shipment.getCustomsTaxAmountUsd() : BigDecimal.ZERO;
        var otherCost = shipment.getAllocatedOtherCostUsd() != null ? shipment.getAllocatedOtherCostUsd() : BigDecimal.ZERO;

        var totalCost = companyCostsTotal
            .add(commissionCost1)
            .add(commissionCost2)
            .add(taxCost)
            .add(otherCost)
            .setScale(2, RoundingMode.HALF_UP);

        dto.setTotalCostUsd(totalCost);

        // 公式：利润(USD) = 收汇金额 - 总成本(USD)
        var profitUsd = forexUsd.subtract(totalCost);
        dto.setProfitUsd(profitUsd);

        // 公式：利润率 = 利润 / 收汇金额 × 100
        if (forexUsd.compareTo(BigDecimal.ZERO) > 0) {
            dto.setProfitRate(profitUsd
                .divide(forexUsd, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP));
        } else {
            dto.setProfitRate(BigDecimal.ZERO);
        }

        dto.setCompanyCosts(companyCosts.stream()
            .map(converter::toCompanyCostDto)
            .toList());

        dto.setCompanyShippingCosts(calculateCompanyShippingCosts(companyCosts));

        return dto;
    }

    private List<BulkShipmentCompanyShippingCostDto> calculateCompanyShippingCosts(List<BulkShipmentCompanyCost> companyCosts) {
        var shippingCosts = companyCosts.stream()
            .filter(c -> c.getCostType() == CostType.SHIPPING
                && c.getCompany() != null
                && c.getFeeTypeCate() != null
                && c.getGoodType() != null)
            .toList();

        var grouped = shippingCosts.stream()
            .collect(Collectors.groupingBy(
                c -> c.getCompany().getId(),
                Collectors.groupingBy(
                    c -> c.getFeeTypeCate(),
                    Collectors.groupingBy(c -> c.getGoodType()))));

        var result = new java.util.ArrayList<BulkShipmentCompanyShippingCostDto>();

        for (var companyEntry : grouped.entrySet()) {
            var companyId = companyEntry.getKey();

            for (var cateEntry : companyEntry.getValue().entrySet()) {
                var feeTypeCate = cateEntry.getKey();

                for (var goodTypeEntry : cateEntry.getValue().entrySet()) {
                    var goodType = goodTypeEntry.getKey();
                    var items = goodTypeEntry.getValue();

                    var amountUsd = items.stream()
                        .map(c -> c.getAmountUsd() != null ? c.getAmountUsd() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .setScale(3, RoundingMode.HALF_UP);

                    var dto = new BulkShipmentCompanyShippingCostDto();
                    dto.setCompanyId(companyId);
                    dto.setFeeTypeCate(feeTypeCate);
                    dto.setGoodType(goodType);
                    dto.setAmountUsd(amountUsd);
                    result.add(dto);
                }
            }
        }

        return result;
    }
}