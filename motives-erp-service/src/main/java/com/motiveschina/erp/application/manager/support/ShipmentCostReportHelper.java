package com.motiveschina.erp.application.manager.support;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.application.converter.CompanyConverter;
import com.motiveschina.erp.application.model.dto.CompanyDto;
import com.motiveschina.erp.application.model.dto.ExchangeRateDto;
import com.motiveschina.erp.application.model.query.FinancialCostReportQuery;
import com.motiveschina.erp.domain.bulk.budget.BulkBudget;
import com.motiveschina.erp.domain.bulk.cost.BulkCostStatus;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedger;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedgerRepository;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingDeptRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingUserRepository;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ShipmentCostReportHelper {

    private final BulkShipmentRepository shipmentRepository;
    private final ShipmentCostLedgerRepository costLedgerRepository;
    private final CompanyRepository companyRepository;
    private final DingUserRepository dingUserRepository;
    private final DingDeptRepository dingDeptRepository;
    private final CompanyConverter companyConverter;

    public List<BulkShipment> readShipments(FinancialCostReportQuery query) {
        var spec = Specifications.query(BulkShipment.class)
            .and(query.getProductionRegion() != null, (root, q, b) -> b.equal(root.get("outboundFactory").get("region"), query.getProductionRegion()))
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

    public List<ShipmentCostLedger> readCostLedgers(List<BulkShipment> shipments) {
        var shipmentIds = shipments.stream().map(BulkShipment::getId).toList();
        return costLedgerRepository.findByShipmentIdInWithDetails(shipmentIds);
    }

    public List<ShipmentCostLedger> getLedgersForShipment(List<ShipmentCostLedger> allLedgers, Long shipmentId) {
        return allLedgers.stream()
            .filter(c -> c.getShipment() != null && c.getShipment().getId().equals(shipmentId))
            .toList();
    }

    public String getOrderPo(BulkShipment shipment) {
        if (shipment.getProductionSchedule() == null) return null;
        if (shipment.getProductionSchedule().getBulkOrder() == null) return null;
        return shipment.getProductionSchedule().getBulkOrder().getPo();
    }

    public String getFactoryName(BulkShipment shipment) {
        if (shipment.getProductionSchedule() == null) return null;
        if (shipment.getProductionSchedule().getContract() == null) return null;
        if (shipment.getProductionSchedule().getContract().getProductionFactory() == null) return null;
        var factory = shipment.getProductionSchedule().getContract().getProductionFactory();
        return factory.getShortName() != null ? factory.getShortName() : factory.getName();
    }

    public BulkBudget getBudget(BulkShipment shipment) {
        if (shipment.getProductionSchedule() == null) return null;
        if (shipment.getProductionSchedule().getBulkOrder() == null) return null;
        return shipment.getProductionSchedule().getBulkOrder().getBudget();
    }

    public String formatExchangeRates(BulkShipment shipment) {
        if (shipment.getBulkCost() == null || CollUtil.isEmpty(shipment.getBulkCost().getExchangeRates())) {
            return null;
        }
        return shipment.getBulkCost().getExchangeRates().stream()
            .map(er -> er.getCurrency() + "=" + er.getRate().setScale(4, RoundingMode.HALF_UP).toString())
            .collect(Collectors.joining(", "));
    }

    public List<ExchangeRateDto> getExchangeRateDtos(BulkShipment shipment) {
        if (shipment.getBulkCost() == null || CollUtil.isEmpty(shipment.getBulkCost().getExchangeRates())) {
            return null;
        }
        return shipment.getBulkCost().getExchangeRates().stream().map(er -> {
            var erDto = new ExchangeRateDto();
            erDto.setCurrency(er.getCurrency());
            erDto.setRate(er.getRate());
            return erDto;
        }).toList();
    }

    public void fillCostCreateInfo(BulkShipment shipment, HasCostCreateInfo target) {
        if (shipment.getBulkCost() != null) {
            var cost = shipment.getBulkCost();
            target.setShipmentCostId(cost.getId());
            target.setCostId(cost.getId());
            target.setCostNo(cost.getNo() != null ? cost.getNo().toString() : null);
            target.setCostCreateBy(cost.getCreateBy());
            if (cost.getCreateBy() != null) {
                dingUserRepository.findById(cost.getCreateBy()).ifPresent(user -> {
                    target.setCostCreateByName(user.getName());
                    dingDeptRepository.findByDeptId(user.getDeptId()).ifPresent(dept -> target.setCostCreateByDeptName(dept.getName()));
                });
            }
        }
    }

    public void fillBaseInfo(BulkShipment shipment, HasBaseInfo target) {
        target.setId(shipment.getId());
        target.setShipmentId(shipment.getId());
        target.setInvoiceNo(shipment.getInvoiceNo());
        target.setShipDate(shipment.getShipDate());
        target.setShipQuantity(shipment.getShipQuantity());
        var orderPo = getOrderPo(shipment);
        if (orderPo != null) target.setOrderPo(orderPo);
        if (shipment.getEmlHead() != null) target.setEmlHead(shipment.getEmlHead().getEmlNo());
        if (shipment.getCustomer() != null) {
            target.setCustomerId(shipment.getCustomer().getId());
            target.setCustomerShortName(shipment.getCustomer().getShortName());
        }
        if (shipment.getStyle() != null) {
            target.setStyleId(shipment.getStyle().getId());
            target.setStyleNo(shipment.getStyle().getStyleNo());
        }
        var factoryName = getFactoryName(shipment);
        if (factoryName != null) target.setFactoryName(factoryName);
        if (shipment.getSettlementCompany() != null) target.setSettlementCompanyName(shipment.getSettlementCompany().getShortName());
        var budget = getBudget(shipment);
        if (budget != null) {
            target.setBudgetId(budget.getId());
            target.setBudgetNo(budget.getNo() != null ? budget.getNo().toString() : null);
        }
        target.setExchangeRates(formatExchangeRates(shipment));
    }

    public <T> BigDecimal sumAndScale(List<T> items, Predicate<T> filter, Function<T, BigDecimal> mapper, int scale) {
        if (CollUtil.isEmpty(items)) {
            return BigDecimal.ZERO.setScale(scale, RoundingMode.HALF_UP);
        }
        return items.stream()
            .filter(filter)
            .map(mapper)
            .map(NumberUtil::nullToZero)
            .map(value -> value.setScale(scale, RoundingMode.HALF_UP))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<CompanyDto> getAllCompanies() {
        return companyRepository.findAll().stream()
            .sorted(Comparator.comparingInt(a -> NumberUtil.nullToZero(a.getDisplayOrder())))
            .map(companyConverter::toDto)
            .toList();
    }

    public BigDecimal getForeignExchangeUsd(BulkShipment shipment) {
        return NumberUtil.round(NumberUtil.nullToZero(shipment.getTotalAmount()), 2);
    }

    public java.util.Optional<com.motiveschina.erp.domain.sys.user.identity.DingUser> getDingUser(Long userId) {
        if (userId == null) return java.util.Optional.empty();
        return dingUserRepository.findById(userId);
    }

    public java.util.Optional<com.motiveschina.erp.domain.sys.user.identity.DingDept> getDingDept(Long deptId) {
        if (deptId == null) return java.util.Optional.empty();
        return dingDeptRepository.findByDeptId(deptId);
    }

    public interface HasBaseInfo {
        void setId(Long id);
        void setShipmentId(Long shipmentId);
        void setInvoiceNo(String invoiceNo);
        void setShipDate(java.time.LocalDate shipDate);
        void setShipQuantity(Integer shipQuantity);
        void setOrderPo(String orderPo);
        void setEmlHead(String emlHead);
        void setCustomerId(Long customerId);
        void setCustomerShortName(String customerShortName);
        void setStyleId(Long styleId);
        void setStyleNo(String styleNo);
        void setFactoryName(String factoryName);
        void setSettlementCompanyName(String settlementCompanyName);
        void setBudgetId(Long budgetId);
        void setBudgetNo(String budgetNo);
        void setExchangeRates(String exchangeRates);
    }

    public interface HasCostCreateInfo {
        void setShipmentCostId(Long shipmentCostId);
        void setCostId(Long costId);
        void setCostNo(String costNo);
        void setCostCreateBy(Long costCreateBy);
        void setCostCreateByName(String costCreateByName);
        void setCostCreateByDeptName(String costCreateByDeptName);
    }
}
