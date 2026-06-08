package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentItemDto;
import com.motiveschina.erp.application.model.vo.BulkCostVo;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipment;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipmentItem;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementRepository;
import com.motiveschina.erp.domain.shipment.brokerage.ExportOrderRepository;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipmentOrderRepository;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class BulkShipmentConverter {

    private final ExportOrderRepository exportOrderRepository;
    private final BulkShipmentOrderRepository bulkShipmentOrderRepository;
    private final ProductionReportRepository productionReportRepository;
    private final ProductionSettlementRepository productionSettlementRepository;

    public BulkShipmentDto toDto(BulkShipment shipment) {
        if (shipment == null) return null;
        var outbound = shipment.getOutboundFactory();
        var taking = shipment.getTakingFactory();
        var emlFactory = shipment.getEmlFactory();
        if (emlFactory == null && shipment.getEmlHead() != null) {
            emlFactory = shipment.getEmlHead().getFactory();
        }

        var dto = BeanUtil.copyProperties(shipment, BulkShipmentDto.class);
        dto.setOutboundFactoryId(outbound != null ? outbound.getId() : null);
        dto.setOutboundFactory(Optional.ofNullable(outbound).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        dto.setTakingFactoryId(taking != null ? taking.getId() : null);
        dto.setTakingFactory(Optional.ofNullable(taking).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        dto.setEmlFactoryId(emlFactory != null ? emlFactory.getId() : null);
        dto.setEmlFactory(Optional.ofNullable(emlFactory).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        dto.setExportOrder(Optional.ofNullable(shipment.getExportOrderId()).flatMap(exportOrderRepository::findById).map(d -> BeanUtil.copyProperties(d, ExportOrderVo.class)).orElse(null));
        dto.setBulkShipmentOrder(Optional.ofNullable(shipment.getBulkShipmentOrderId()).flatMap(bulkShipmentOrderRepository::findById).map(d -> BeanUtil.copyProperties(d, BulkShipmentOrderVo.class)).orElse(null));

        var bulkOrder = shipment.getBulkOrder();
        if (bulkOrder != null) {
            dto.setBulkOrderId(bulkOrder.getId());
            var bulkOrderVo = BeanUtil.copyProperties(bulkOrder, BulkOrderVo.class, "items", "customer", "style", "takingFactory", "productionFactory");
            dto.setBulkOrder(bulkOrderVo);
        }

        var schedule = shipment.getProductionSchedule();
        if (schedule != null) {
            dto.setProductionScheduleId(schedule.getId());
            var scheduleVo = BeanUtil.copyProperties(schedule, ProductionScheduleVo.class);
            var producedQty = productionReportRepository.findBySchedule_Id(schedule.getId()).stream()
                .mapToInt(report -> report.getPackagingQuantity() != null ? report.getPackagingQuantity() : 0)
                .sum();
            scheduleVo.setProducedQty(producedQty);
            if (schedule.getBulkOrder() != null && CollectionUtils.isNotEmpty(schedule.getBulkOrder().getItems())) {
                var deliveredSum = schedule.getBulkOrder().getItems().stream()
                    .mapToInt(i -> i.getDeliveredQty() != null ? i.getDeliveredQty() : 0)
                    .sum();
                scheduleVo.setDeliveredQty(deliveredSum);
            }
            dto.setProductionSchedule(scheduleVo);
            if (schedule.getContract() != null && schedule.getContract().getCompany() != null) {
                dto.setCompany(BeanUtil.copyProperties(schedule.getContract().getCompany(), CompanyVo.class));
            }
        }

        if (shipment.getEmlHead() != null) {
            dto.setEmlHeadId(shipment.getEmlHead().getId());
            var emlVo = new SasNptsEmlHeadVo();
            emlVo.setId(shipment.getEmlHead().getId());
            emlVo.setEmlNo(shipment.getEmlHead().getEmlNo());
            emlVo.setEmlType(shipment.getEmlHead().getEmlType());
            emlVo.setBizopEtpsNm(shipment.getEmlHead().getBizopEtpsNm());
            dto.setEmlHead(emlVo);
        }

        dto.setEmlItemNo(shipment.getEmlItemNo());
        dto.setItemNo(shipment.getItemNo());
        dto.setIsShipped(shipment.getIsShipped());
        dto.setIsSettled(shipment.getIsSettled());
        dto.setSettlement(Optional.ofNullable(shipment.getSettlementId())
            .flatMap(productionSettlementRepository::findById)
            .map(s -> BeanUtil.copyProperties(s, ProductionSettlementVo.class))
            .orElse(null));

        var cost = shipment.getBulkCost();
        if (cost != null) {
            dto.setIsCost(shipment.getIsCost());
            var costVo = new BulkCostVo();
            costVo.setId(cost.getId());
            costVo.setNo(cost.getNo());
            costVo.setStatus(cost.getStatus());
            dto.setBulkCost(costVo);
        } else {
            dto.setIsCost(false);
            dto.setBulkCost(null);
        }

        if (shipment.getItems() != null) {
            dto.setItems(shipment.getItems().stream()
                .map(this::toItemDto)
                .collect(Collectors.toList()));
        }

        dto.setMaterialCostUsd(shipment.getMaterialCostUsd());
        dto.setProcessingCost(shipment.getProcessingCost());
        dto.setProcessingCostUsd(shipment.getProcessingCostUsd());
        dto.setProcessingCostWithoutTax(shipment.getProcessingCostWithoutTax());
        dto.setProcessingTaxRate(shipment.getProcessingTaxRate());
        dto.setShippingCost(shipment.getShippingCost());
        dto.setShippingCostUsd(shipment.getShippingCostUsd());
        dto.setTotalCostUsd(shipment.getTotalCostUsd());
        dto.setFobAmountUsd(shipment.getFobAmountUsd());
        dto.setCustomsUnitPrice(shipment.getCustomsUnitPrice());
        dto.setTariffRate(shipment.getTariffRate());
        dto.setTariffAmount(shipment.getTariffAmount());
        dto.setCurrency(shipment.getCurrency());

        // 规则：使用已存储的单价字段，不再实时计算
        dto.setCostUnitPrice(shipment.getCostUnitPrice());
        dto.setClearanceUnitPrice(shipment.getClearanceUnitPrice());
        dto.setCostRate(shipment.getCostRate());
        dto.setForexExchangeAmount(shipment.getForexExchangeAmount());

        dto.setTariffSettlementId(shipment.getTariffSettlementId());
        dto.setTariffSettlementAmount(shipment.getTariffSettlementAmount());
        dto.setIsTariffSettled(shipment.getIsTariffSettled());

        return dto;
    }

    public BulkShipmentItemDto toItemDto(BulkShipmentItem item) {
        if (item == null) return null;
        var dto = BeanUtil.copyProperties(item, BulkShipmentItemDto.class);
        if (item.getBulkOrderItem() != null) {
            dto.setBulkOrderItemId(item.getBulkOrderItem().getId());
        }
        return dto;
    }

    public BulkShipmentDto toSettlementShipmentDto(BulkShipment shipment) {
        if (shipment == null) return null;
        var dto = new BulkShipmentDto();
        dto.setId(shipment.getId());
        dto.setShipDate(shipment.getShipDate());
        dto.setShipQuantity(shipment.getShipQuantity());
        dto.setSettlementId(shipment.getSettlementId());
        dto.setIsSettled(shipment.getIsSettled());
        dto.setMaterialReturnProgress(shipment.getMaterialReturnProgress());
        dto.setSettlement(Optional.ofNullable(shipment.getSettlementId())
            .flatMap(productionSettlementRepository::findById)
            .map(s -> BeanUtil.copyProperties(s, ProductionSettlementVo.class))
            .orElse(null));
        dto.setSettledQty(shipment.getSettledQty());
        dto.setSettledUnitPrice(shipment.getSettledUnitPrice());
        dto.setSettledAmount(shipment.getSettledAmount());
        dto.setTotalFeeAmount(shipment.getTotalFeeAmount());
        dto.setFeeAmountForCost(shipment.getFeeAmountForCost());
        dto.setAllocatedFeeAmount(shipment.getAllocatedFeeAmount());
        dto.setInvoiceUnitPrice(shipment.getInvoiceUnitPrice());
        dto.setSettlementRemark(shipment.getSettlementRemark());
        dto.setIsShipped(shipment.getIsShipped());
        dto.setIsFinal(shipment.getIsFinal());
        if (shipment.getOutboundFactory() != null) {
            dto.setOutboundFactoryId(shipment.getOutboundFactory().getId());
        }
        if (shipment.getStyle() != null) {
            dto.setStyleId(shipment.getStyle().getId());
            dto.setStyle(BeanUtil.copyProperties(shipment.getStyle(), StyleVo.class));
        }
        if (shipment.getProductionSchedule() != null) {
            dto.setProductionScheduleId(shipment.getProductionSchedule().getId());
            var scheduleVo = new ProductionScheduleVo();
            scheduleVo.setId(shipment.getProductionSchedule().getId());
            scheduleVo.setUnitPrice(shipment.getProductionSchedule().getUnitPrice());
            dto.setProductionSchedule(scheduleVo);
        }
        var bulkOrder = shipment.getBulkOrder();
        if (bulkOrder != null) {
            dto.setBulkOrderId(bulkOrder.getId());
            dto.setBulkOrder(BeanUtil.copyProperties(bulkOrder, BulkOrderVo.class, "items", "customer", "style", "takingFactory", "productionFactory"));
        }
        return dto;
    }
}
