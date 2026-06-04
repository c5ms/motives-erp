package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SinosureBulkShipmentDto;
import com.motiveschina.erp.application.model.vo.SinosureBulkShipmentExportVo;
import com.motiveschina.erp.domain.shipment.exp.BulkShipment;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBooking;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 成衣走货计划转换器（出口险详情页展示）
 * 定位：数据转换层
 */
@Component
@RequiredArgsConstructor
public class SinosureBulkShipmentConverter {

    private final ShipmentBookingRepository shipmentBookingRepository;

    public SinosureBulkShipmentDto toDto(BulkShipment shipment) {
        var dto = new SinosureBulkShipmentDto();
        dto.setId(shipment.getId());
        dto.setNo(shipment.getNo() != null ? shipment.getNo().toString() : null);
        dto.setInvoiceNo(shipment.getInvoiceNo());
        dto.setCurrency(shipment.getCurrency());
        dto.setHsCode(shipment.getHsCode());

        if (shipment.getCustomer() != null) {
            var customerVo = new SinosureBulkShipmentDto.CustomerVo();
            customerVo.setId(shipment.getCustomer().getId());
            customerVo.setShortName(shipment.getCustomer().getShortName());
            dto.setCustomerVo(customerVo);

            dto.setInsuranceBuyerCode(shipment.getCustomer().getInsuranceBuyerCode());
            dto.setPaymentMethod(shipment.getCustomer().getPaymentMethod());
            dto.setCreditDays(shipment.getCustomer().getCreditDays());

            // 公式：投保金额 = 出口单价 × 走货数量 × (投保比例 / 100)
            if (shipment.getShippingUnitPrice() != null && shipment.getShipQuantity() != null) {
                var ratio = shipment.getCustomer().getInsuranceRatio();
                if (ratio != null) {
                    var insuredAmount = shipment.getShippingUnitPrice()
                        .multiply(BigDecimal.valueOf(shipment.getShipQuantity()))
                        .multiply(ratio)
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                    dto.setInsuredAmount(insuredAmount);
                }
            }
        }

        if (shipment.getShipmentBookingId() != null) {
            var booking = shipmentBookingRepository.findById(shipment.getShipmentBookingId());
            if (booking.isPresent()) {
                dto.setDepartureDate(booking.get().getDepartureDate());
                dto.setTransportType(booking.get().getTransportType());
            }
        }

        return dto;
    }

    public SinosureBulkShipmentExportVo toExportVo(BulkShipment shipment, int seqNo) {
        var vo = new SinosureBulkShipmentExportVo();
        vo.setSeqNo(String.valueOf(seqNo));
        vo.setInvoiceNo(shipment.getInvoiceNo());
        vo.setCurrency(shipment.getCurrency());
        vo.setHsCode(shipment.getHsCode());

        if (shipment.getCustomer() != null) {
            vo.setInsuranceBuyerCode(shipment.getCustomer().getInsuranceBuyerCode());
            vo.setPaymentMethod(shipment.getCustomer().getPaymentMethod());
            vo.setPaymentMethodForFee(shipment.getCustomer().getPaymentMethod());
            if (shipment.getCustomer().getCreditDays() != null) {
                vo.setCreditDays(String.valueOf(shipment.getCustomer().getCreditDays()));
            }
            vo.setCustomerShortName(shipment.getCustomer().getShortName());

            // 公式：投保金额 = 出口单价 × 走货数量 × (投保比例 / 100)
            if (shipment.getShippingUnitPrice() != null && shipment.getShipQuantity() != null) {
                var ratio = shipment.getCustomer().getInsuranceRatio();
                if (ratio != null) {
                    var insuredAmount = shipment.getShippingUnitPrice()
                        .multiply(BigDecimal.valueOf(shipment.getShipQuantity()))
                        .multiply(ratio)
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                    vo.setInsuredAmount(insuredAmount.toString());
                }
            }
        }

        if (shipment.getShipmentBookingId() != null) {
            var booking = shipmentBookingRepository.findById(shipment.getShipmentBookingId());
            if (booking.isPresent()) {
                vo.setEffectiveDate(booking.get().getDepartureDate());
                vo.setTransportTypeText(toTransportTypeText(booking.get().getTransportType()));
            }
        }

        return vo;
    }

    private String toTransportTypeText(String transportType) {
        if (transportType == null) {
            return null;
        }
        return switch (transportType) {
            case "EXPRESS" -> "国际快递";
            case "LAND_DOMESTIC" -> "国内陆运";
            case "LAND_INTERNATIONAL" -> "国际陆运";
            case "AIR" -> "空运";
            case "SEA" -> "海运";
            default -> transportType;
        };
    }
}