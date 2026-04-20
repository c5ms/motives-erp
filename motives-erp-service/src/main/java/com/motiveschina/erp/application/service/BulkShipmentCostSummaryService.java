package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.BulkShipmentCostSummaryConverter;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostSummaryItemDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostSummaryQueryResultDto;
import com.motiveschina.erp.application.model.query.BulkShipmentCostSummaryQuery;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCompanyCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCompanyCostRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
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
            .and(query.getSubmitDateStart() != null,
                (root, q, b) -> b.greaterThanOrEqualTo(root.get("shipmentCost").get("updateAt"),
                    query.getSubmitDateStart().atStartOfDay()))
            .and(query.getSubmitDateEnd() != null,
                (root, q, b) -> b.lessThan(root.get("shipmentCost").get("updateAt"),
                    query.getSubmitDateEnd().plusDays(1).atStartOfDay()))
            .and((root, q, b) -> b.isNotNull(root.get("shipmentCost")))
            .and((root, q, b) -> b.equal(root.get("status"), BulkShipmentStatus.EFFECTIVE))
            .getSpec();

        var shipmentPage = shipmentRepository.findAll(spec, pageable);
        var shipmentIds = shipmentPage.getContent().stream()
            .map(BulkShipment::getId)
            .toList();

        var result = new BulkShipmentCostSummaryQueryResultDto();

        if (shipmentIds.isEmpty()) {
            result.setPage(new PageImpl<>(List.of(), pageable, shipmentPage.getTotalElements()));
            result.setCompanyNames(getAllCompanyNames());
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
        result.setCompanyNames(getAllCompanyNames());
        result.setTotalShipQuantity(totalShipQuantity);
        result.setTotalMaterialCostUsd(totalMaterialCostUsd);
        result.setTotalProcessingCostUsd(totalProcessingCostUsd);
        result.setTotalShippingCostUsd(totalShippingCostUsd);
        result.setTotalCostUsd(totalCostUsd);
        result.setTotalForeignExchange(totalForeignExchange);
        result.setTotalProfit(totalProfit);
        return result;
    }

    private List<String> getAllCompanyNames() {
        return companyRepository.findAll().stream()
            .map(c -> c.getShortName() != null ? c.getShortName() : c.getName())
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
        dto.setCommissionCost1Usd(shipment.getCommissionCost1Usd());
        dto.setCommissionCost2Usd(shipment.getCommissionCost2Usd());
        dto.setTaxCostUsd(shipment.getAllocatedTaxCostUsd());
        dto.setOtherCostUsd(shipment.getAllocatedOtherCostUsd());
        dto.setMaterialExportCostUsd(shipment.getAllocatedMaterialExportCostUsd());

        var forexUsd = shipment.getTotalAmount() != null ? shipment.getTotalAmount() : BigDecimal.ZERO;
        dto.setForeignExchangeAmountUsd(forexUsd);

        var companyCostsTotal = companyCosts.stream()
            .map(c -> c.getAmountUsd() != null ? c.getAmountUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        var commissionCost1 = dto.getCommissionCost1Usd() != null ? dto.getCommissionCost1Usd() : BigDecimal.ZERO;
        var commissionCost2 = dto.getCommissionCost2Usd() != null ? dto.getCommissionCost2Usd() : BigDecimal.ZERO;

        var totalCost = companyCostsTotal
            .add(commissionCost1)
            .add(commissionCost2)
            .add(dto.getTaxCostUsd() != null ? dto.getTaxCostUsd() : BigDecimal.ZERO)
            .add(dto.getShippingCostUsd() != null ? dto.getShippingCostUsd() : BigDecimal.ZERO)
            .add(dto.getOtherCostUsd() != null ? dto.getOtherCostUsd() : BigDecimal.ZERO)
            .add(dto.getMaterialExportCostUsd() != null ? dto.getMaterialExportCostUsd() : BigDecimal.ZERO);

        dto.setProfitUsd(forexUsd.subtract(totalCost));

        if (forexUsd.compareTo(BigDecimal.ZERO) > 0) {
            dto.setProfitRate(dto.getProfitUsd()
                .divide(forexUsd, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP));
        } else {
            dto.setProfitRate(BigDecimal.ZERO);
        }

        dto.setCompanyCosts(companyCosts.stream()
            .map(converter::toCompanyCostDto)
            .toList());

        return dto;
    }
}