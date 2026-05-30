package com.motiveschina.erp.application.service;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.application.manager.support.ShipmentCostReportHelper;
import com.motiveschina.erp.application.model.dto.AmoebaConsolidatedCostReportDto;
import com.motiveschina.erp.application.model.dto.AmoebaConsolidatedCostReportItemDto;
import com.motiveschina.erp.application.model.query.FinancialCostReportQuery;
import com.motiveschina.erp.domain.core.model.CostType;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedger;
import com.motiveschina.erp.domain.shipment.exp.BulkShipment;
import com.motiveschina.erp.framework.utils.AmountUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AmoebaConsolidatedCostReportService {

    private final ShipmentCostReportHelper helper;

    @Transactional(readOnly = true)
    public AmoebaConsolidatedCostReportDto query(FinancialCostReportQuery query) {
        var shipments = helper.readShipments(query);
        var costLedgers = helper.readCostLedgers(shipments);
        return assembleReport(shipments, costLedgers);
    }

    private AmoebaConsolidatedCostReportDto assembleReport(List<BulkShipment> shipments, List<ShipmentCostLedger> costLedgers) {
        var items = shipments.stream()
            .map(s -> toItemDto(s, helper.getLedgersForShipment(costLedgers, s.getId())))
            .toList();
        var report = new AmoebaConsolidatedCostReportDto();
        report.setItems(items);
        report.setTotalShipQuantity(items.stream().mapToInt(i -> NumberUtil.nullToZero(i.getShipQuantity())).sum());
        report.setTotalFabricFeeUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getFabricFeeUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalAccessoryFeeUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getAccessoryFeeUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalProcessingFeeUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getProcessingFeeUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalTransportFeeUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getTransportFeeUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalTaxFeeUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getTaxFeeUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalCommissionFeeUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getCommissionFeeUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalOtherFeeUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getOtherFeeUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalCostUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getTotalCostUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalForeignExchangeUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getForeignExchangeUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalProfitUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getProfitUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        var totalForeignExchange = report.getTotalForeignExchangeUsd();
        if (NumberUtil.isGreater(totalForeignExchange, BigDecimal.ZERO)) {
            report.setAvgProfitRate(NumberUtil.round(report.getTotalProfitUsd().divide(totalForeignExchange, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)), 2));
        } else {
            report.setAvgProfitRate(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }
        return report;
    }

    private AmoebaConsolidatedCostReportItemDto toItemDto(BulkShipment shipment, List<ShipmentCostLedger> costLedgers) {
        var item = new AmoebaConsolidatedCostReportItemDto();
        fillBaseInfo(item, shipment);
        fillCostCreateInfo(item, shipment);
        assembleCostData(item, costLedgers);
        assembleProfitData(item, shipment, costLedgers);
        return item;
    }

    private void fillBaseInfo(AmoebaConsolidatedCostReportItemDto item, BulkShipment shipment) {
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

    private void fillCostCreateInfo(AmoebaConsolidatedCostReportItemDto item, BulkShipment shipment) {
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

    private void assembleCostData(AmoebaConsolidatedCostReportItemDto item, List<ShipmentCostLedger> costLedgers) {
        var fabricFeeUsd = helper.sumAndScale(costLedgers, c -> c.getCostType() == CostType.FABRIC_RAW, ShipmentCostLedger::getAmountUsd, 2);
        item.setFabricFeeUsd(fabricFeeUsd);
        var accessoryFeeUsd = helper.sumAndScale(costLedgers, c -> c.getCostType() == CostType.ACCESSORY_RAW, ShipmentCostLedger::getAmountUsd, 2);
        item.setAccessoryFeeUsd(accessoryFeeUsd);
        var processingFeeUsd = helper.sumAndScale(costLedgers, c -> c.getCostType() == CostType.PROCESSING_RAW, ShipmentCostLedger::getAmountUsd, 2);
        item.setProcessingFeeUsd(processingFeeUsd);
        var transportFeeUsd = helper.sumAndScale(costLedgers, c -> c.getCostType().isLogisticsFee(), ShipmentCostLedger::getAmountUsd, 2);
        item.setTransportFeeUsd(transportFeeUsd);
        var taxFeeUsd = helper.sumAndScale(costLedgers, c -> c.getCostType() == CostType.TAX, ShipmentCostLedger::getAmountUsd, 2);
        item.setTaxFeeUsd(taxFeeUsd);
        var commission1Usd = helper.sumAndScale(costLedgers, c -> c.getCostType() == CostType.COMMISSION1, ShipmentCostLedger::getAmountUsd, 2);
        var commission2Usd = helper.sumAndScale(costLedgers, c -> c.getCostType() == CostType.COMMISSION2, ShipmentCostLedger::getAmountUsd, 2);
        item.setCommissionFeeUsd(NumberUtil.round(commission1Usd.add(commission2Usd), 2));
        var otherFeeUsd = helper.sumAndScale(costLedgers, c -> c.getCostType() == CostType.OTHER, ShipmentCostLedger::getAmountUsd, 2);
        item.setOtherFeeUsd(otherFeeUsd);
        var totalCostUsd = NumberUtil.round(
            fabricFeeUsd.add(accessoryFeeUsd).add(processingFeeUsd).add(transportFeeUsd).add(taxFeeUsd).add(item.getCommissionFeeUsd()).add(otherFeeUsd), 2);
        item.setTotalCostUsd(totalCostUsd);
    }

    private void assembleProfitData(AmoebaConsolidatedCostReportItemDto item, BulkShipment shipment, List<ShipmentCostLedger> costLedgers) {
        var forexUsd = helper.getForeignExchangeUsd(shipment);
        item.setForeignExchangeUsd(forexUsd);
        var profit = NumberUtil.round(forexUsd.subtract(item.getTotalCostUsd()), 2);
        item.setProfitUsd(profit);
        var profitRate = NumberUtil.isGreater(forexUsd, BigDecimal.ZERO)
            ? NumberUtil.round(profit.divide(forexUsd, 4, BigDecimal.ROUND_HALF_UP).multiply(BigDecimal.valueOf(100)), 2)
            : BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_UP);
        item.setProfitRate(profitRate);
    }
}
