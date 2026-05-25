package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.application.converter.CompanyConverter;
import com.motiveschina.erp.application.converter.ShipmentCostLedgerConverter;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.query.FinancialCostReportQuery;
import com.motiveschina.erp.domain.bulk.budget.BulkBudget;
import com.motiveschina.erp.domain.bulk.cost.BulkCostStatus;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.core.model.CostType;
import com.motiveschina.erp.domain.core.model.Money;
import com.motiveschina.erp.domain.core.model.Region;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedger;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedgerRepository;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingDeptRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingUserRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AmountUtil;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 财务成本报表服务
 * <p>
 * 业务目的：统计出货单成本明细，按币种分组生成报表
 * <p>
 * 设计思想：
 * 筛选规则分散 → 提取筛选方法 → 修改一处生效
 * 汇总模式重复 → 封装 sumAndScale() → 新增只需1行
 */
@Service
@RequiredArgsConstructor
public class FinancialCostReportService {

    private final BulkShipmentRepository shipmentRepository;
    private final ShipmentCostLedgerRepository costLedgerRepository;
    private final CompanyRepository companyRepository;
    private final DingUserRepository dingUserRepository;
    private final DingDeptRepository dingDeptRepository;
    private final ShipmentCostLedgerConverter converter;
    private final CompanyConverter companyConverter;

    /**
     * 查询财务成本报表
     * <p>
     * 查询流程：
     * 步骤1：读取出货单（Specification + 内存过滤）
     * 步骤2：读取成本台账（根据 shipmentIds 批量查询）
     * 步骤3：组装报表（构建明细项 + 计算汇总）
     * <p>
     * 原因1：成本台账依赖出货单ID，必须先读取出货单
     */
    @Transactional(readOnly = true)
    public FinancialCostReportDto query(FinancialCostReportQuery query) {
        var shipments = readShipments(query);
        var costLedgers = readCostLedgers(shipments);
        return assembleReport(shipments, costLedgers);
    }

    private List<BulkShipment> readShipments(FinancialCostReportQuery query) {
        var spec = Specifications.query(BulkShipment.class)
            .and(query.getCustomerId() != null, (root, q, b) -> b.equal(root.get("customer").get("id"), query.getCustomerId()))
            .and(query.getStyleId() != null, (root, q, b) -> b.equal(root.get("style").get("id"), query.getStyleId()))
            .and(query.getShipDateStart() != null, (root, q, b) -> b.greaterThanOrEqualTo(root.get("shipDate"), query.getShipDateStart()))
            .and(query.getShipDateEnd() != null, (root, q, b) -> b.lessThanOrEqualTo(root.get("shipDate"), query.getShipDateEnd()))
            .and((root, q, b) -> b.isNotNull(root.get("bulkCost")))
            .and((root, q, b) -> b.equal(root.get("bulkCost").get("status"), BulkCostStatus.EFFECTIVE))
            .and((root, q, b) -> b.equal(root.get("status"), BulkShipmentStatus.EFFECTIVE))
            .getSpec();
        var shipments = shipmentRepository.findAll(spec);
        shipments = filterByInvoiceNo(shipments, query.getInvoiceNo());
        shipments = filterByCostNo(shipments, query.getCostNo());
        shipments = filterByOrderPo(shipments, query.getOrderPo());
        return shipments;
    }

    private List<BulkShipment> filterByInvoiceNo(List<BulkShipment> shipments, String invoiceNo) {
        if (StringUtils.isBlank(invoiceNo)) return shipments;
        return shipments.stream().filter(s -> s.getInvoiceNo() != null && s.getInvoiceNo().contains(invoiceNo)).toList();
    }

    private List<BulkShipment> filterByCostNo(List<BulkShipment> shipments, String costNo) {
        if (StringUtils.isBlank(costNo)) return shipments;
        return shipments.stream()
            .filter(s -> s.getBulkCost() != null)
            .filter(s -> s.getBulkCost().getNo() != null)
            .filter(s -> s.getBulkCost().getNo().toString().contains(costNo))
            .toList();
    }

    private List<BulkShipment> filterByOrderPo(List<BulkShipment> shipments, String orderPo) {
        if (StringUtils.isBlank(orderPo)) return shipments;
        return shipments.stream()
            .filter(s -> s.getProductionSchedule() != null)
            .filter(s -> s.getProductionSchedule().getBulkOrder() != null)
            .filter(s -> s.getProductionSchedule().getBulkOrder().getPo() != null)
            .filter(s -> s.getProductionSchedule().getBulkOrder().getPo().contains(orderPo))
            .toList();
    }

    private List<ShipmentCostLedger> readCostLedgers(List<BulkShipment> shipments) {
        var shipmentIds = shipments.stream().map(BulkShipment::getId).toList();
        return costLedgerRepository.findByShipmentIdInWithDetails(shipmentIds);
    }

    private FinancialCostReportDto assembleReport(List<BulkShipment> shipments, List<ShipmentCostLedger> costLedgers) {
        var costLedgerMap = costLedgers.stream().collect(Collectors.groupingBy(c -> c.getShipment().getId()));
        var items = shipments.stream().map(s -> toItemDto(s, costLedgerMap.getOrDefault(s.getId(), List.of()))).toList();
        var report = new FinancialCostReportDto();
        report.setItems(items);
        report.setCompanies(getAllCompanies());
        report.setTotalShipQuantity(items.stream().mapToInt(i -> NumberUtil.nullToZero(i.getShipQuantity())).sum());
        report.setTotalMaterialCostUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getMaterialCostUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalProcessingCostUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getProcessingCostUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalShippingCostUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getShippingCostUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalCostUsd(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getTotalCostUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalForeignExchange(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getForeignExchangeAmountUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalProfit(items.stream().map(i -> AmountUtil.roundMoney(NumberUtil.nullToZero(i.getProfitUsd()))).reduce(BigDecimal.ZERO, BigDecimal::add));
        return report;
    }

    private FinancialCostReportItemDto toItemDto(BulkShipment shipment, List<ShipmentCostLedger> costLedgers) {
        var item = new FinancialCostReportItemDto();
        assembleBaseInfo(item, shipment);
        assembleCostData(item, shipment, costLedgers);
        assembleProfitData(item, shipment, costLedgers);
        item.setCompanyShippingCosts(calculateCompanyShippingCosts(costLedgers));
        return item;
    }

    private void assembleBaseInfo(FinancialCostReportItemDto item, BulkShipment shipment) {
        item.setId(shipment.getId());
        item.setShipmentId(shipment.getId());
        item.setInvoiceNo(shipment.getInvoiceNo());
        item.setShipDate(shipment.getShipDate());
        item.setShipQuantity(shipment.getShipQuantity());
        var orderPo = getOrderPo(shipment);
        if (orderPo != null) item.setOrderPo(orderPo);
        if (shipment.getEmlHead() != null) item.setEmlHead(shipment.getEmlHead().getEmlNo());
        if (shipment.getBulkCost() != null) {
            var cost = shipment.getBulkCost();
            item.setShipmentCostId(cost.getId());
            item.setCostId(cost.getId());
            item.setCostNo(cost.getNo() != null ? cost.getNo().toString() : null);
            item.setCostCreateBy(cost.getCreateBy());
            if (cost.getCreateBy() != null) {
                dingUserRepository.findById(cost.getCreateBy()).ifPresent(user -> {
                    item.setCostCreateByName(user.getName());
                    dingDeptRepository.findByDeptId(user.getDeptId()).ifPresent(dept -> item.setCostCreateByDeptName(dept.getName()));
                });
            }
            if (CollUtil.isNotEmpty(cost.getExchangeRates())) {
                item.setExchangeRates(cost.getExchangeRates().stream().map(er -> {
                    var erDto = new ExchangeRateDto();
                    erDto.setCurrency(er.getCurrency());
                    erDto.setRate(er.getRate());
                    return erDto;
                }).toList());
            }
        }
        if (shipment.getCustomer() != null) {
            item.setCustomerId(shipment.getCustomer().getId());
            item.setCustomerShortName(shipment.getCustomer().getShortName());
        }
        if (shipment.getStyle() != null) {
            item.setStyleId(shipment.getStyle().getId());
            item.setStyleNo(shipment.getStyle().getStyleNo());
        }
        var factoryName = getFactoryName(shipment);
        if (factoryName != null) item.setFactoryName(factoryName);
        if (shipment.getSettlementCompany() != null) item.setSettlementCompanyName(shipment.getSettlementCompany().getShortName());
        var budget = getBudget(shipment);
        if (budget != null) {
            item.setBudgetId(budget.getId());
            item.setBudgetNo(budget.getNo() != null ? budget.getNo().toString() : null);
        }
    }

    private String getOrderPo(BulkShipment shipment) {
        if (shipment.getProductionSchedule() == null) return null;
        if (shipment.getProductionSchedule().getBulkOrder() == null) return null;
        return shipment.getProductionSchedule().getBulkOrder().getPo();
    }

    private String getFactoryName(BulkShipment shipment) {
        if (shipment.getProductionSchedule() == null) return null;
        if (shipment.getProductionSchedule().getContract() == null) return null;
        if (shipment.getProductionSchedule().getContract().getProductionFactory() == null) return null;
        var factory = shipment.getProductionSchedule().getContract().getProductionFactory();
        return factory.getShortName() != null ? factory.getShortName() : factory.getName();
    }

    private BulkBudget getBudget(BulkShipment shipment) {
        if (shipment.getProductionSchedule() == null) return null;
        if (shipment.getProductionSchedule().getBulkOrder() == null) return null;
        return shipment.getProductionSchedule().getBulkOrder().getBudget();
    }

    private void assembleCostData(FinancialCostReportItemDto item, BulkShipment shipment, List<ShipmentCostLedger> costLedgers) {
        // 公式：$物料成本 = Σ(FABRIC_RAW + ACCESSORY_RAW).amountUsd，排除加价类型
        // 规则：中间计算不舍入，最后才舍入到2位小数
        var materialCostUsd = sumAndScale(costLedgers,
            c -> c.getCostType() == CostType.FABRIC_RAW || c.getCostType() == CostType.ACCESSORY_RAW,
            ShipmentCostLedger::getAmountUsd, 2);
        item.setMaterialCostUsd(materialCostUsd);
        // 公式：$加工费 = Σ(PROCESSING_RAW).amountUsd，排除加价类型
        var processingCostUsd = sumAndScale(costLedgers,
            c -> c.getCostType() == CostType.PROCESSING_RAW,
            ShipmentCostLedger::getAmountUsd, 2);
        item.setProcessingCostUsd(processingCostUsd);
        // 公式：$运输成本 = Σ(FREIGHT + ORIGIN_PORT_FEE + DEST_PORT_FEE).amountUsd
        var shippingCostUsd = sumAndScale(costLedgers,
            c -> c.getCostType().isLogisticsFee(),
            ShipmentCostLedger::getAmountUsd, 2);
        item.setShippingCostUsd(shippingCostUsd);
        // 公式：$成本合计 = Σ(所有非MARKUP类型).amountUsd，包括税金、佣金、其他费用
        // 规则：成本合计直接从成本账统计，不使用分项相加，避免中间舍入导致的精度损失
        // 成本合计 = 物料成本 + 加工费 + 运输成本 + 税金 + 佣金1 + 佣金2 + 其他费用，排除主体间加价（MARKUP类型）
        var totalCostUsd = sumAndScale(costLedgers, c -> !c.getCostType().isMarkup(), ShipmentCostLedger::getAmountUsd, 2);
        item.setTotalCostUsd(totalCostUsd);
        // 公式：美元面料成本 = 汇总(筛选(非海外+非人民币+面料)的美元金额)
        var fabricCostUsd = sumAndScale(costLedgers, this::isDomesticUsdFabricCost, ShipmentCostLedger::getAmountUsd, 2);
        item.setFabricCostUsd(fabricCostUsd);
        // 公式：美元辅料成本 = 汇总(筛选(非海外+非人民币+辅料)的美元金额)
        var accessoryCostUsd = sumAndScale(costLedgers, this::isDomesticUsdAccessoryCost, ShipmentCostLedger::getAmountUsd, 2);
        item.setAccessoryCostUsd(accessoryCostUsd);
        var domesticCostUsd = NumberUtil.round(fabricCostUsd.add(accessoryCostUsd), 2);
        item.setDomesticCostUsd(domesticCostUsd);
        // 公式：人民币面料成本 = 汇总(筛选(非海外+人民币+面料)的不含税金额)
        var fabricCostRmb = sumAndScale(costLedgers, this::isDomesticRmbFabricCost, ShipmentCostLedger::getAmountWithoutTax, 2);
        item.setFabricCostRmb(fabricCostRmb);
        // 公式：人民币辅料成本 = 汇总(筛选(非海外+人民币+辅料)的不含税金额)
        var accessoryCostRmb = sumAndScale(costLedgers, this::isDomesticRmbAccessoryCost, ShipmentCostLedger::getAmountWithoutTax, 2);
        item.setAccessoryCostRmb(accessoryCostRmb);
        // 公式：人民币加工费(不含税) = 汇总(筛选(非海外+人民币+加工费)的不含税金额)
        var processingCostRmbWithoutTax = sumAndScale(costLedgers, this::isDomesticRmbProcessingCost, ShipmentCostLedger::getAmountWithoutTax, 2);
        item.setProcessingCostRmbWithoutTax(processingCostRmbWithoutTax);
        // 公式：人民币加工费(含税) = 汇总(筛选(非海外+人民币+加工费)的含税金额)
        var processingCostRmbWithTax = sumAndScale(costLedgers, this::isDomesticRmbProcessingCost, ShipmentCostLedger::getAmountWithTax, 2);
        item.setProcessingCostRmbWithTax(processingCostRmbWithTax);
        // 公式：人民币港杂费 = 汇总(筛选(港杂费+人民币)的金额)
        var portFeeRmb = sumAndScale(costLedgers, this::isRmbPortFee, c -> c.getAmount().getAmount(), 2);
        item.setPortFeeRmb(portFeeRmb);
        // 公式：人民币运费 = 汇总(筛选(运费+人民币)的金额)
        var transportFeeRmb = sumAndScale(costLedgers, this::isRmbTransportFee, c -> c.getAmount().getAmount(), 2);
        item.setTransportFeeRmb(transportFeeRmb);
        var domesticCostRmb = NumberUtil.round(fabricCostRmb.add(accessoryCostRmb).add(processingCostRmbWithoutTax), 2);
        item.setDomesticCostRmb(domesticCostRmb);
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

private void assembleProfitData(FinancialCostReportItemDto item, BulkShipment shipment, List<ShipmentCostLedger> costLedgers) {
        // 显示税金、佣金、其他费用（仅用于报表展示，不参与利润计算）
        var taxCostUsd = sumAndScale(costLedgers, c -> c.getCostType() == CostType.TAX, ShipmentCostLedger::getAmountUsd, 2);
        item.setTaxCostUsd(taxCostUsd);
        var commissionCost1Usd = sumAndScale(costLedgers, c -> c.getCostType() == CostType.COMMISSION1, ShipmentCostLedger::getAmountUsd, 2);
        item.setCommissionCost1Usd(commissionCost1Usd);
        var commissionCost2Usd = sumAndScale(costLedgers, c -> c.getCostType() == CostType.COMMISSION2, ShipmentCostLedger::getAmountUsd, 2);
        item.setCommissionCost2Usd(commissionCost2Usd);
        var otherCostUsd = sumAndScale(costLedgers, c -> c.getCostType() == CostType.OTHER, ShipmentCostLedger::getAmountUsd, 2);
        item.setOtherCostUsd(otherCostUsd);
        var forexUsd = NumberUtil.nullToZero(shipment.getTotalAmount());
        item.setForeignExchangeAmountUsd(NumberUtil.round(forexUsd, 2));
        // 公式：总成本(USD) = Σ(非加价成本.amountUsd)，过滤主体间加价（MARKUP类型）
        // 规则：总成本已包含税金、佣金、其他费用，避免重复计算
        var totalCost = sumAndScale(costLedgers, c -> !c.getCostType().isMarkup(), ShipmentCostLedger::getAmountUsd, 2);
        // 公式：利润 = 收汇金额 - 总成本(USD)
        var profit = NumberUtil.round(forexUsd.subtract(totalCost), 2);
        item.setProfitUsd(profit);
        // 公式：利润率 = 利润 / 收汇金额 × 100
        var profitRate = NumberUtil.isGreater(forexUsd, BigDecimal.ZERO)
            ? NumberUtil.round(profit.divide(forexUsd, 4, BigDecimal.ROUND_HALF_UP).multiply(BigDecimal.valueOf(100)), 2)
            : BigDecimal.ZERO.setScale(2, BigDecimal.ROUND_HALF_UP);
        item.setProfitRate(profitRate);
    }

private List<FinancialCostReportItemDto.CompanyShippingCost> calculateCompanyShippingCosts(List<ShipmentCostLedger> costLedgers) {
        var result = new java.util.ArrayList<FinancialCostReportItemDto.CompanyShippingCost>();
        var overseasLedgers = costLedgers.stream()
            .filter(c -> c.getProductionRegion() == Region.OVERSEAS)
            .toList();
        result.addAll(calculateCompanyMaterialCosts(overseasLedgers));
        result.addAll(calculateCompanyLogisticsCosts(overseasLedgers));
        return result;
    }

    private List<FinancialCostReportItemDto.CompanyShippingCost> calculateCompanyMaterialCosts(List<ShipmentCostLedger> costLedgers) {
        var materialCosts = costLedgers.stream()
            .filter(c -> {
                // RAW 类型需要 ownerCompany
                if (c.getCostType() == CostType.FABRIC_RAW
                    || c.getCostType() == CostType.ACCESSORY_RAW
                    || c.getCostType() == CostType.PROCESSING_RAW) {
                    return c.getOwnerCompany() != null;
                }
                // MARKUP 类型需要 counterpartyCompany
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
                // MARKUP 类型按 counterpartyCompanyId 归属（卖方=国内公司）
                if (c.getCostType() == CostType.FABRIC_MARKUP
                    || c.getCostType() == CostType.ACCESSORY_MARKUP
                    || c.getCostType() == CostType.PROCESSING_MARKUP) {
                    return c.getCounterpartyCompany().getId();
                }
                // RAW 类型按 ownerCompanyId 归属
                return c.getOwnerCompany().getId();
            },
                Collectors.groupingBy(c -> c.getCostType())));
        var result = new java.util.ArrayList<FinancialCostReportItemDto.CompanyShippingCost>();
        for (var companyEntry : grouped.entrySet()) {
            var companyId = companyEntry.getKey();
            for (var costTypeEntry : companyEntry.getValue().entrySet()) {
                var costType = costTypeEntry.getKey();
                var items = costTypeEntry.getValue();
                var amountUsd = sumAndScale(items, c -> true, ShipmentCostLedger::getAmountUsd, 3);
                var dto = new FinancialCostReportItemDto.CompanyShippingCost();
                dto.setCompanyId(companyId);
                dto.setFeeTypeCate(costType);
                dto.setAmountUsd(amountUsd);
                result.add(dto);
            }
        }
        return result;
    }

    private List<FinancialCostReportItemDto.CompanyShippingCost> calculateCompanyLogisticsCosts(List<ShipmentCostLedger> costLedgers) {
        var logisticsCosts = costLedgers.stream()
            .filter(c -> c.getCostType().isLogisticsFee())
            .filter(c -> c.getOwnerCompany() != null)
            .filter(c -> c.getFeeType() != null)
            .filter(c -> c.getGoodType() != null)
            .toList();
        var grouped = logisticsCosts.stream()
            .collect(Collectors.groupingBy(c -> c.getOwnerCompany().getId(),
                Collectors.groupingBy(c -> c.getFeeType().getCostType(), Collectors.groupingBy(c -> c.getGoodType()))));
        var result = new java.util.ArrayList<FinancialCostReportItemDto.CompanyShippingCost>();
        for (var companyEntry : grouped.entrySet()) {
            var companyId = companyEntry.getKey();
            for (var cateEntry : companyEntry.getValue().entrySet()) {
                var feeTypeCate = cateEntry.getKey();
                for (var goodTypeEntry : cateEntry.getValue().entrySet()) {
                    var goodType = goodTypeEntry.getKey();
                    var items = goodTypeEntry.getValue();
                    var amountUsd = sumAndScale(items, c -> true, ShipmentCostLedger::getAmountUsd, 3);
                    var dto = new FinancialCostReportItemDto.CompanyShippingCost();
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

    // todo 如果发现其他报表类业务也需要，则提取ReportUtil 类
    // 规则：逐位舍入后求和，确保与前端显示一致（前端显示保留2位小数，用户手动求和可能与后端汇总一致）
    private  <T> BigDecimal sumAndScale(List<T> items, Predicate<T> filter, Function<T, BigDecimal> mapper, int scale) {
        if (CollUtil.isEmpty(items)) {
            return BigDecimal.ZERO.setScale(scale, RoundingMode.HALF_UP);
        }
        return items.stream()
            .filter(filter)
            .map(mapper)
            .map(NumberUtil::nullToZero)
            .map(value -> value.setScale(scale, RoundingMode.HALF_UP))  // 逐位舍入，确保与前端显示一致
            .reduce(BigDecimal.ZERO, BigDecimal::add);                   // 求和
    }

    private List<CompanyDto> getAllCompanies() {
        return companyRepository.findAll().stream()
            .sorted(Comparator.comparingInt(a -> NumberUtil.nullToZero(a.getDisplayOrder())))
            .map(companyConverter::toDto)
            .toList();
    }


}
