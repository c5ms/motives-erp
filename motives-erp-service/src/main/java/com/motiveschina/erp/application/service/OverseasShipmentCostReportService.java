package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.application.manager.support.ShipmentCostReportHelper;
import com.motiveschina.erp.application.model.dto.CompanyDto;
import com.motiveschina.erp.application.model.dto.OverseasShipmentCostReportDto;
import com.motiveschina.erp.application.model.dto.OverseasShipmentCostReportItemDto;
import com.motiveschina.erp.application.model.query.FinancialCostReportQuery;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.core.model.CostType;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.Region;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedger;
import com.motiveschina.erp.framework.utils.AmountUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OverseasShipmentCostReportService {

    private final ShipmentCostReportHelper helper;

    @Transactional(readOnly = true)
    public OverseasShipmentCostReportDto query(FinancialCostReportQuery query) {
        query.setProductionRegion(Region.OVERSEAS);
        var shipments = helper.readShipments(query);
        var costLedgers = helper.readCostLedgers(shipments);
        return assembleReport(shipments, costLedgers);
    }

    private OverseasShipmentCostReportDto assembleReport(List<BulkShipment> shipments, List<ShipmentCostLedger> costLedgers) {
        var items = shipments.stream()
            .map(s -> toItemDto(s, helper.getLedgersForShipment(costLedgers, s.getId())))
            .toList();
        var report = new OverseasShipmentCostReportDto();
        report.setItems(items);
        report.setCompanies(helper.getAllCompanies());
        report.setTotalShipQuantity(items.stream().mapToInt(i -> NumberUtil.nullToZero(i.getShipQuantity())).sum());
        report.setTotalMaterialCostUsd(calculateTotalMaterialCost(items));
        report.setTotalProcessingCostUsd(calculateTotalProcessingCost(items));
        report.setTotalShippingCostUsd(calculateTotalShippingCost(items));
        report.setTotalTaxCostUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getTaxCostUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalCommissionCost1Usd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getCommissionCost1Usd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalCommissionCost2Usd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getCommissionCost2Usd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalOtherCostUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getOtherCostUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalCostUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getTotalCostUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalForeignExchangeUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getForeignExchangeUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalProfitUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getProfitUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        var totalForeignExchange = report.getTotalForeignExchangeUsd();
        if (NumberUtil.isGreater(totalForeignExchange, BigDecimal.ZERO)) {
            report.setAvgProfitRate(NumberUtil.round(report.getTotalProfitUsd().divide(totalForeignExchange, 4, BigDecimal.ROUND_HALF_UP).multiply(BigDecimal.valueOf(100)), 2));
        } else {
            report.setAvgProfitRate(BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_UP));
        }
        return report;
    }

    private BigDecimal calculateTotalMaterialCost(List<OverseasShipmentCostReportItemDto> items) {
        return items.stream()
            .flatMap(i -> i.getCompanyCostDetails() != null ? i.getCompanyCostDetails().stream() : List.<OverseasShipmentCostReportItemDto.CompanyCostDetail>of().stream())
            .map(d -> AmountUtil.roundMoney(NumberUtil.nullToZero(d.getFabricRawUsd()).add(NumberUtil.nullToZero(d.getAccessoryRawUsd()))))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateTotalProcessingCost(List<OverseasShipmentCostReportItemDto> items) {
        return items.stream()
            .flatMap(i -> i.getCompanyCostDetails() != null ? i.getCompanyCostDetails().stream() : List.<OverseasShipmentCostReportItemDto.CompanyCostDetail>of().stream())
            .map(d -> AmountUtil.roundMoney(NumberUtil.nullToZero(d.getProcessingRawUsd())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateTotalShippingCost(List<OverseasShipmentCostReportItemDto> items) {
        return items.stream()
            .flatMap(i -> i.getCompanyCostDetails() != null ? i.getCompanyCostDetails().stream() : List.<OverseasShipmentCostReportItemDto.CompanyCostDetail>of().stream())
            .map(d -> AmountUtil.roundMoney(
                NumberUtil.nullToZero(d.getBulkOriginPortFeeUsd())
                    .add(NumberUtil.nullToZero(d.getBulkDestPortFeeUsd()))
                    .add(NumberUtil.nullToZero(d.getBulkFreightUsd()))
                    .add(NumberUtil.nullToZero(d.getMaterialLogisticsUsd()))))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateTotalCost(List<OverseasShipmentCostReportItemDto> items) {
        return items.stream()
            .flatMap(i -> i.getCompanyCostDetails() != null ? i.getCompanyCostDetails().stream() : List.<OverseasShipmentCostReportItemDto.CompanyCostDetail>of().stream())
            .map(d -> AmountUtil.roundMoney(
                NumberUtil.nullToZero(d.getFabricRawUsd())
                    .add(NumberUtil.nullToZero(d.getAccessoryRawUsd()))
                    .add(NumberUtil.nullToZero(d.getProcessingRawUsd()))
                    .add(NumberUtil.nullToZero(d.getBulkOriginPortFeeUsd()))
                    .add(NumberUtil.nullToZero(d.getBulkDestPortFeeUsd()))
                    .add(NumberUtil.nullToZero(d.getBulkFreightUsd()))
                    .add(NumberUtil.nullToZero(d.getMaterialLogisticsUsd()))))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private OverseasShipmentCostReportItemDto toItemDto(BulkShipment shipment, List<ShipmentCostLedger> costLedgers) {
        var item = new OverseasShipmentCostReportItemDto();
        fillBaseInfo(item, shipment);
        fillCostCreateInfo(item, shipment);
        item.setCompanyCostDetails(calculateCompanyCostDetails(costLedgers));
        assembleSummaryData(item, shipment, costLedgers);
        return item;
    }

    private void assembleSummaryData(OverseasShipmentCostReportItemDto item, BulkShipment shipment, List<ShipmentCostLedger> costLedgers) {
        var taxCostUsd = helper.sumAndScale(costLedgers, c -> c.getCostType() == CostType.TAX, ShipmentCostLedger::getAmountUsd, 2);
        item.setTaxCostUsd(taxCostUsd);
        var commissionCost1Usd = helper.sumAndScale(costLedgers, c -> c.getCostType() == CostType.COMMISSION1, ShipmentCostLedger::getAmountUsd, 2);
        item.setCommissionCost1Usd(commissionCost1Usd);
        var commissionCost2Usd = helper.sumAndScale(costLedgers, c -> c.getCostType() == CostType.COMMISSION2, ShipmentCostLedger::getAmountUsd, 2);
        item.setCommissionCost2Usd(commissionCost2Usd);
        var otherCostUsd = helper.sumAndScale(costLedgers, c -> c.getCostType() == CostType.OTHER, ShipmentCostLedger::getAmountUsd, 2);
        item.setOtherCostUsd(otherCostUsd);
        var totalCost = helper.sumAndScale(costLedgers, c -> !c.getCostType().isMarkup(), ShipmentCostLedger::getAmountUsd, 2);
        item.setTotalCostUsd(totalCost);
        var forexUsd = helper.getForeignExchangeUsd(shipment);
        item.setForeignExchangeUsd(forexUsd);
        var profit = NumberUtil.round(forexUsd.subtract(totalCost), 2);
        item.setProfitUsd(profit);
        var profitRate = NumberUtil.isGreater(forexUsd, BigDecimal.ZERO)
            ? NumberUtil.round(profit.divide(forexUsd, 4, BigDecimal.ROUND_HALF_UP).multiply(BigDecimal.valueOf(100)), 2)
            : BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_UP);
        item.setProfitRate(profitRate);
    }

    private void fillBaseInfo(OverseasShipmentCostReportItemDto item, BulkShipment shipment) {
        item.setId(shipment.getId());
        item.setShipmentId(shipment.getId());
        item.setInvoiceNo(shipment.getInvoiceNo());
        item.setShipDate(shipment.getShipDate());
        item.setShipQuantity(shipment.getShipQuantity());
        var orderPo = helper.getOrderPo(shipment);
        if (orderPo != null) item.setOrderPo(orderPo);
        if (shipment.getEmlHead() != null) item.setEmlHead(shipment.getEmlHead().getEmlNo());
        if (shipment.getCustomer() != null) {
            item.setCustomerId(shipment.getCustomer().getId());
            item.setCustomerShortName(shipment.getCustomer().getShortName());
        }
        if (shipment.getStyle() != null) {
            item.setStyleId(shipment.getStyle().getId());
            item.setStyleNo(shipment.getStyle().getStyleNo());
        }
        var factoryName = helper.getFactoryName(shipment);
        if (factoryName != null) item.setFactoryName(factoryName);
        if (shipment.getSettlementCompany() != null) item.setSettlementCompanyName(shipment.getSettlementCompany().getShortName());
        var budget = helper.getBudget(shipment);
        if (budget != null) {
            item.setBudgetId(budget.getId());
            item.setBudgetNo(budget.getNo() != null ? budget.getNo().toString() : null);
        }
        item.setExchangeRates(helper.formatExchangeRates(shipment));
    }

    private void fillCostCreateInfo(OverseasShipmentCostReportItemDto item, BulkShipment shipment) {
        if (shipment.getBulkCost() != null) {
            var cost = shipment.getBulkCost();
            item.setShipmentCostId(cost.getId());
            item.setCostId(cost.getId());
            item.setCostNo(cost.getNo() != null ? cost.getNo().toString() : null);
            item.setCostCreateBy(cost.getCreateBy());
            if (cost.getCreateBy() != null) {
                helper.getDingUser(cost.getCreateBy()).ifPresent(user -> {
                    item.setCostCreateByName(user.getName());
                    helper.getDingDept(user.getDeptId()).ifPresent(dept -> item.setCostCreateByDeptName(dept.getName()));
                });
            }
        }
    }

    private List<OverseasShipmentCostReportItemDto.CompanyCostDetail> calculateCompanyCostDetails(List<ShipmentCostLedger> costLedgers) {
        var overseasLedgers = costLedgers.stream()
            .filter(c -> c.getProductionRegion() == Region.OVERSEAS)
            .toList();
        var materialCostDetails = calculateCompanyMaterialCosts(overseasLedgers);
        var logisticsCostDetails = calculateCompanyLogisticsCosts(overseasLedgers);
        return mergeCostDetails(materialCostDetails, logisticsCostDetails);
    }

    private List<OverseasShipmentCostReportItemDto.CompanyCostDetail> calculateCompanyMaterialCosts(List<ShipmentCostLedger> costLedgers) {
        var materialCosts = costLedgers.stream()
            .filter(c -> {
                if (c.getCostType() == CostType.FABRIC_RAW
                    || c.getCostType() == CostType.ACCESSORY_RAW
                    || c.getCostType() == CostType.PROCESSING_RAW) {
                    return c.getOwnerCompany() != null;
                }
                return c.getCounterpartyCompany() != null;
            })
            .filter(c -> c.getCostType() == CostType.FABRIC_RAW
                || c.getCostType() == CostType.FABRIC_MARKUP
                || c.getCostType() == CostType.ACCESSORY_RAW
                || c.getCostType() == CostType.ACCESSORY_MARKUP
                || c.getCostType() == CostType.PROCESSING_RAW
                || c.getCostType() == CostType.PROCESSING_MARKUP)
            .toList();
        var grouped = materialCosts.stream()
            .collect(Collectors.groupingBy(c -> {
                if (c.getCostType() == CostType.FABRIC_MARKUP
                    || c.getCostType() == CostType.ACCESSORY_MARKUP
                    || c.getCostType() == CostType.PROCESSING_MARKUP) {
                    return c.getCounterpartyCompany().getId();
                }
                return c.getOwnerCompany().getId();
            },
                Collectors.groupingBy(c -> c.getCostType())));
        var result = new ArrayList<OverseasShipmentCostReportItemDto.CompanyCostDetail>();
        for (var companyEntry : grouped.entrySet()) {
            var companyId = companyEntry.getKey();
            var detail = new OverseasShipmentCostReportItemDto.CompanyCostDetail();
            detail.setCompanyId(companyId);
            for (var costTypeEntry : companyEntry.getValue().entrySet()) {
                var costType = costTypeEntry.getKey();
                var items = costTypeEntry.getValue();
                var amountUsd = helper.sumAndScale(items, c -> true, ShipmentCostLedger::getAmountUsd, 3);
                switch (costType) {
                    case FABRIC_RAW -> detail.setFabricRawUsd(amountUsd);
                    case FABRIC_MARKUP -> detail.setFabricMarkupUsd(amountUsd);
                    case ACCESSORY_RAW -> detail.setAccessoryRawUsd(amountUsd);
                    case ACCESSORY_MARKUP -> detail.setAccessoryMarkupUsd(amountUsd);
                    case PROCESSING_RAW -> detail.setProcessingRawUsd(amountUsd);
                    case PROCESSING_MARKUP -> detail.setProcessingMarkupUsd(amountUsd);
                }
            }
            result.add(detail);
        }
        return result;
    }

    private List<OverseasShipmentCostReportItemDto.CompanyCostDetail> calculateCompanyLogisticsCosts(List<ShipmentCostLedger> costLedgers) {
        var logisticsCosts = costLedgers.stream()
            .filter(c -> c.getCostType().isLogisticsFee())
            .filter(c -> c.getOwnerCompany() != null)
            .filter(c -> c.getFeeType() != null)
            .filter(c -> c.getGoodType() != null)
            .toList();
        var grouped = logisticsCosts.stream()
            .collect(Collectors.groupingBy(c -> c.getOwnerCompany().getId(),
                Collectors.groupingBy(c -> c.getFeeType().getCostType(),
                    Collectors.groupingBy(c -> c.getGoodType()))));
        var result = new ArrayList<OverseasShipmentCostReportItemDto.CompanyCostDetail>();
        for (var companyEntry : grouped.entrySet()) {
            var companyId = companyEntry.getKey();
            var detail = new OverseasShipmentCostReportItemDto.CompanyCostDetail();
            detail.setCompanyId(companyId);
            for (var cateEntry : companyEntry.getValue().entrySet()) {
                var feeTypeCate = cateEntry.getKey();
                for (var goodTypeEntry : cateEntry.getValue().entrySet()) {
                    var goodType = goodTypeEntry.getKey();
                    var items = goodTypeEntry.getValue();
                    var amountUsd = helper.sumAndScale(items, c -> true, ShipmentCostLedger::getAmountUsd, 3);
                    if (goodType == GoodType.BULK) {
                        if (feeTypeCate == CostType.ORIGIN_PORT_FEE) {
                            detail.setBulkOriginPortFeeUsd(amountUsd);
                        } else if (feeTypeCate == CostType.DEST_PORT_FEE) {
                            detail.setBulkDestPortFeeUsd(amountUsd);
                        } else if (feeTypeCate == CostType.FREIGHT) {
                            detail.setBulkFreightUsd(amountUsd);
                        }
                    } else if (goodType == GoodType.MATERIAL) {
                        detail.setMaterialLogisticsUsd(
                            NumberUtil.nullToZero(detail.getMaterialLogisticsUsd()).add(amountUsd));
                    }
                }
            }
            result.add(detail);
        }
        return result;
    }

    private List<OverseasShipmentCostReportItemDto.CompanyCostDetail> mergeCostDetails(
        List<OverseasShipmentCostReportItemDto.CompanyCostDetail> materialDetails,
        List<OverseasShipmentCostReportItemDto.CompanyCostDetail> logisticsDetails) {
        var mergedMap = new java.util.HashMap<Long, OverseasShipmentCostReportItemDto.CompanyCostDetail>();
        for (var detail : materialDetails) {
            mergedMap.put(detail.getCompanyId(), detail);
        }
        for (var detail : logisticsDetails) {
            var existing = mergedMap.get(detail.getCompanyId());
            if (existing == null) {
                mergedMap.put(detail.getCompanyId(), detail);
            } else {
                existing.setBulkOriginPortFeeUsd(NumberUtil.nullToZero(existing.getBulkOriginPortFeeUsd())
                    .add(NumberUtil.nullToZero(detail.getBulkOriginPortFeeUsd())));
                existing.setBulkDestPortFeeUsd(NumberUtil.nullToZero(existing.getBulkDestPortFeeUsd())
                    .add(NumberUtil.nullToZero(detail.getBulkDestPortFeeUsd())));
                existing.setBulkFreightUsd(NumberUtil.nullToZero(existing.getBulkFreightUsd())
                    .add(NumberUtil.nullToZero(detail.getBulkFreightUsd())));
                existing.setMaterialLogisticsUsd(NumberUtil.nullToZero(existing.getMaterialLogisticsUsd())
                    .add(NumberUtil.nullToZero(detail.getMaterialLogisticsUsd())));
            }
        }
        return new ArrayList<>(mergedMap.values());
    }
}
