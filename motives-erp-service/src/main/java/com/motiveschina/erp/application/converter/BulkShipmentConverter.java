package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.application.manager.PriceCalculator;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentItemDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentItem;
import com.motiveschina.erp.domain.customer.ProfitRateBizType;
import com.motiveschina.erp.domain.customer.ProfitRateRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class BulkShipmentConverter {

    private final DeliveryRequestRepository deliveryRequestRepository;
    private final DeliveryBookingRepository deliveryBookingRepository;
    private final ProductionReportRepository productionReportRepository;
    private final PriceCalculator priceCalculator;
    private final ProfitRateRepository profitRateRepository;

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
        dto.setDeliveryRequest(Optional.ofNullable(shipment.getDeliveryRequestId()).flatMap(deliveryRequestRepository::findById).map(d -> BeanUtil.copyProperties(d, DeliveryRequestVo.class)).orElse(null));
        dto.setDeliveryBooking(Optional.ofNullable(shipment.getDeliveryBookingId()).flatMap(deliveryBookingRepository::findById).map(d -> BeanUtil.copyProperties(d, DeliveryBookingVo.class)).orElse(null));

        var schedule = shipment.getProductionSchedule();
        if (schedule != null) {
            dto.setProductionScheduleId(schedule.getId());
            var scheduleVo = BeanUtil.copyProperties(schedule, ProductionScheduleVo.class);
            var producedQty = productionReportRepository.findByScheduleId(schedule.getId()).stream()
                .mapToInt(report -> report.getPackagingQuantity() != null ? report.getPackagingQuantity() : 0)
                .sum();
            scheduleVo.setProducedQty(producedQty);
            if (CollectionUtils.isNotEmpty(schedule.getItems())) {
                var deliveredSum = schedule.getItems().stream()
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

        // 成本单信息
        var cost = shipment.getShipmentCost();
        if (cost != null) {
            dto.setIsCost(shipment.getIsCost());
            dto.setCostId(cost.getId());
            dto.setCostNo(cost.getNo() != null ? cost.getNo().toString() : null);
            dto.setCostStatus(cost.getStatus() != null ? cost.getStatus().name() : null);
        } else {
            dto.setIsCost(false);
            dto.setCostId(null);
            dto.setCostNo(null);
            dto.setCostStatus(null);
        }

        if (shipment.getItems() != null) {
            dto.setItems(shipment.getItems().stream()
                .map(this::toItemDto)
                .collect(Collectors.toList()));
        }

        dto.setMaterialCostUsd(shipment.getMaterialCostUsd());
        dto.setProcessingCost(shipment.getProcessingCost());
        dto.setShippingCost(shipment.getShippingCost());
        dto.setShippingCostUsd(shipment.getShippingCostUsd());
        dto.setTotalCostUsd(shipment.getTotalCostUsd());
        dto.setFobAmountUsd(shipment.getFobAmountUsd());
        dto.setCustomsUnitPrice(shipment.getCustomsUnitPrice());
        dto.setCustomsTaxRate(shipment.getCustomsTaxRate());
        dto.setCustomsTaxAmountUsd(shipment.getCustomsTaxAmountUsd());
        dto.setCurrency(shipment.getCurrency());

        // 成本价计算
        var costUnitPrice = priceCalculator.calculateBulkShipmentCostUnitPrice(shipment);
        if (costUnitPrice == null) {
            // 无成本单时，使用预估成本价
            costUnitPrice = priceCalculator.calculateBulkShipmentEstimatedCostUnitPrice(shipment);
        }
        dto.setCostUnitPrice(costUnitPrice);

        // 成本率和出口单价计算（国外买方时）
        if (costUnitPrice != null && shipment.getCustomer() != null) {
            var profitRateOpt = profitRateRepository.findByCustomerIdAndEffectiveDateAndBizType(
                shipment.getCustomer().getId(), LocalDate.now(), ProfitRateBizType.BULK);
            if (profitRateOpt.isPresent() && profitRateOpt.get().getCostRate() != null
                && NumberUtil.isGreater(profitRateOpt.get().getCostRate(), BigDecimal.ZERO)) {
                var costRate = profitRateOpt.get().getCostRate();
                dto.setCostRate(costRate);
                // 公式：出口单价 = 成本价 / 成本率
                dto.setAdjustedUnitPrice(costUnitPrice.divide(costRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP));
            }
        }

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
        dto.setNo(shipment.getNo());
        dto.setShipDate(shipment.getShipDate());
        dto.setShipQuantity(shipment.getShipQuantity());
        dto.setSettlementId(shipment.getSettlementId());
        dto.setSettledQty(shipment.getSettledQty());
        dto.setSettledUnitPrice(shipment.getSettledUnitPrice());
        dto.setSettledAmount(shipment.getSettledAmount());
        dto.setTotalFeeAmount(shipment.getTotalFeeAmount());
        dto.setInvoiceUnitPrice(shipment.getInvoiceUnitPrice());
        dto.setSettlementRemark(shipment.getSettlementRemark());
        if (shipment.getOutboundFactory() != null) {
            dto.setOutboundFactoryId(shipment.getOutboundFactory().getId());
        }
        if (shipment.getStyle() != null) {
            dto.setStyleId(shipment.getStyle().getId());
            var styleVo = new StyleVo();
            styleVo.setId(shipment.getStyle().getId());
            styleVo.setStyleNo(shipment.getStyle().getStyleNo());
            dto.setStyle(styleVo);
        }
        if (shipment.getProductionSchedule() != null) {
            dto.setProductionScheduleId(shipment.getProductionSchedule().getId());
            var scheduleVo = new ProductionScheduleVo();
            scheduleVo.setId(shipment.getProductionSchedule().getId());
            scheduleVo.setUnitPrice(shipment.getProductionSchedule().getUnitPrice());
            dto.setProductionSchedule(scheduleVo);
        }
        return dto;
    }
}
