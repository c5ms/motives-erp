package com.motiveschina.erp.application.service;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.application.manager.support.ShipmentCostReportHelper;
import com.motiveschina.erp.application.model.dto.DomesticShipmentCostReportDto;
import com.motiveschina.erp.application.model.dto.DomesticShipmentCostReportItemDto;
import com.motiveschina.erp.application.model.query.FinancialCostReportQuery;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.core.model.CostType;
import com.motiveschina.erp.domain.core.model.Money;
import com.motiveschina.erp.domain.core.model.Region;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedger;
import com.motiveschina.erp.framework.utils.AmountUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DomesticShipmentCostReportService {

    private final ShipmentCostReportHelper helper;

    @Transactional(readOnly = true)
    public DomesticShipmentCostReportDto query(FinancialCostReportQuery query) {
        query.setProductionRegion(Region.DOMESTIC);
        var shipments = helper.readShipments(query);
        var costLedgers = helper.readCostLedgers(shipments);
        return assembleReport(shipments, costLedgers);
    }

    private DomesticShipmentCostReportDto assembleReport(List<BulkShipment> shipments, List<ShipmentCostLedger> costLedgers) {
        var costLedgerMap = costLedgers.stream().collect(Collectors.groupingBy(c -> c.getShipment().getId()));
        var items = shipments.stream()
            .map(s -> toItemDto(s, helper.getLedgersForShipment(costLedgers, s.getId())))
            .toList();
        var report = new DomesticShipmentCostReportDto();
        report.setItems(items);
        report.setTotalShipQuantity(items.stream().mapToInt(i -> NumberUtil.nullToZero(i.getShipQuantity())).sum());
        report.setTotalFabricCostRmb(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getFabricCostRmb()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalAccessoryCostRmb(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getAccessoryCostRmb()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalProcessingCostRmb(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getProcessingCostRmbWithoutTax()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalPortFeeRmb(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getPortFeeRmb()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalTransportFeeRmb(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getTransportFeeRmb()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalDomesticCostRmb(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getDomesticCostRmb()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalDomesticCostUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getDomesticCostUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        return report;
    }

    private DomesticShipmentCostReportItemDto toItemDto(BulkShipment shipment, List<ShipmentCostLedger> costLedgers) {
        var item = new DomesticShipmentCostReportItemDto();
        fillBaseInfo(item, shipment);
        fillCostCreateInfo(item, shipment);
        assembleCostData(item, shipment, costLedgers);
        return item;
    }

    private void fillBaseInfo(DomesticShipmentCostReportItemDto item, BulkShipment shipment) {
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

    private void fillCostCreateInfo(DomesticShipmentCostReportItemDto item, BulkShipment shipment) {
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

    private void assembleCostData(DomesticShipmentCostReportItemDto item, BulkShipment shipment, List<ShipmentCostLedger> costLedgers) {
        var fabricCostUsd = helper.sumAndScale(costLedgers, this::isDomesticUsdFabricCost, ShipmentCostLedger::getAmountUsd, 2);
        item.setFabricCostUsd(fabricCostUsd);
        var accessoryCostUsd = helper.sumAndScale(costLedgers, this::isDomesticUsdAccessoryCost, ShipmentCostLedger::getAmountUsd, 2);
        item.setAccessoryCostUsd(accessoryCostUsd);
        item.setDomesticCostUsd(NumberUtil.round(fabricCostUsd.add(accessoryCostUsd), 2));
        var fabricCostRmb = helper.sumAndScale(costLedgers, this::isDomesticRmbFabricCost, ShipmentCostLedger::getAmountWithoutTax, 2);
        item.setFabricCostRmb(fabricCostRmb);
        var accessoryCostRmb = helper.sumAndScale(costLedgers, this::isDomesticRmbAccessoryCost, ShipmentCostLedger::getAmountWithoutTax, 2);
        item.setAccessoryCostRmb(accessoryCostRmb);
        var processingCostRmbWithoutTax = helper.sumAndScale(costLedgers, this::isDomesticRmbProcessingCost, ShipmentCostLedger::getAmountWithoutTax, 2);
        item.setProcessingCostRmbWithoutTax(processingCostRmbWithoutTax);
        var processingCostRmbWithTax = helper.sumAndScale(costLedgers, this::isDomesticRmbProcessingCost, ShipmentCostLedger::getAmountWithTax, 2);
        item.setProcessingCostRmbWithTax(processingCostRmbWithTax);
        var portFeeRmb = helper.sumAndScale(costLedgers, this::isRmbPortFee, c -> c.getAmount().getAmount(), 2);
        item.setPortFeeRmb(portFeeRmb);
        var transportFeeRmb = helper.sumAndScale(costLedgers, this::isRmbTransportFee, c -> c.getAmount().getAmount(), 2);
        item.setTransportFeeRmb(transportFeeRmb);
        item.setDomesticCostRmb(NumberUtil.round(fabricCostRmb.add(accessoryCostRmb).add(processingCostRmbWithoutTax), 2));
    }

    private boolean isDomesticUsdFabricCost(ShipmentCostLedger ledger) {
        return ledger.getProductionRegion() == Region.DOMESTIC
            && !Money.isRmb(ledger.getAmount().getCurrency())
            && ledger.getCostType() == CostType.FABRIC_RAW;
    }

    private boolean isDomesticUsdAccessoryCost(ShipmentCostLedger ledger) {
        return ledger.getProductionRegion() == Region.DOMESTIC
            && !Money.isRmb(ledger.getAmount().getCurrency())
            && ledger.getCostType() == CostType.ACCESSORY_RAW;
    }

    private boolean isDomesticRmbFabricCost(ShipmentCostLedger ledger) {
        return ledger.getProductionRegion() == Region.DOMESTIC
            && Money.isRmb(ledger.getAmount().getCurrency())
            && ledger.getCostType() == CostType.FABRIC_RAW;
    }

    private boolean isDomesticRmbAccessoryCost(ShipmentCostLedger ledger) {
        return ledger.getProductionRegion() == Region.DOMESTIC
            && Money.isRmb(ledger.getAmount().getCurrency())
            && ledger.getCostType() == CostType.ACCESSORY_RAW;
    }

    private boolean isDomesticRmbProcessingCost(ShipmentCostLedger ledger) {
        return ledger.getProductionRegion() == Region.DOMESTIC
            && Money.isRmb(ledger.getAmount().getCurrency())
            && ledger.getCostType() == CostType.PROCESSING_RAW;
    }

    private boolean isRmbPortFee(ShipmentCostLedger ledger) {
        return ledger.getProductionRegion() == Region.DOMESTIC
            && (ledger.getCostType() == CostType.ORIGIN_PORT_FEE || ledger.getCostType() == CostType.DEST_PORT_FEE)
            && Money.isRmb(ledger.getAmount().getCurrency());
    }

    private boolean isRmbTransportFee(ShipmentCostLedger ledger) {
        return ledger.getProductionRegion() == Region.DOMESTIC
            && ledger.getCostType() == CostType.FREIGHT
            && Money.isRmb(ledger.getAmount().getCurrency());
    }
}
