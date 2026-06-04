package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SinosureBulkShipmentDto;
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

            if (shipment.getCustomsUnitPrice() != null && shipment.getShipQuantity() != null) {
                var ratio = shipment.getCustomer().getInsuranceRatio();
                if (ratio != null) {
                    var insuredAmount = shipment.getCustomsUnitPrice()
                        .multiply(BigDecimal.valueOf(shipment.getShipQuantity()))
                        .multiply(ratio)
                        .setScale(2, RoundingMode.HALF_UP);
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
}