package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.LogisticsAcceptanceVo;
import com.motiveschina.erp.domain.shipment.customs.CustomsAcceptanceRepository;
import com.motiveschina.erp.domain.shipment.logistics.LogisticsAcceptanceRepository;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrder;
import com.motiveschina.erp.domain.core.model.GoodType;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ShipmentOrderConverter {

    private final LogisticsAcceptanceRepository logisticsAcceptanceRepository;
    private final CustomsAcceptanceRepository customsAcceptanceRepository;
    private final ModelMapper modelMapper;


    public ShipmentOrderDto toDto(ShipmentOrder shipmentOrder) {
        if (shipmentOrder == null) return null;
        String invoiceNo;
        if (shipmentOrder.getGoodType() == GoodType.MATERIAL) {
            invoiceNo = shipmentOrder.getInvoiceNo();
        } else {
            var invoiceNos = shipmentOrder.getInvoiceNos();
            invoiceNo = (invoiceNos != null && !invoiceNos.isEmpty())
                ? String.join("/", invoiceNos) : null;
        }
        var logisticsAcceptanceId = shipmentOrder.getLogisticsAcceptanceId();
        var customsAcceptanceId = shipmentOrder.getCustomsAcceptanceId();
        var customsAcceptanceNo = Optional.ofNullable(customsAcceptanceId)
            .flatMap(customsAcceptanceRepository::findById)
            .map(d -> d.getNo() != null ? d.getNo().toString() : null)
            .orElse(null);
        return modelMapper.map(shipmentOrder, ShipmentOrderDto.class)
            .setDeliveryType(shipmentOrder.getGoodType())
            .setCustomsType(shipmentOrder.getCustomsType())
            .setCustomerVo(Optional.ofNullable(shipmentOrder.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setNo(shipmentOrder.getNo() != null ? shipmentOrder.getNo().toString() : null)
            .setInvoiceNo(invoiceNo)
            .setDeliveryOrderId(logisticsAcceptanceId)
            .setLogisticsAcceptanceVo(Optional.ofNullable(logisticsAcceptanceId).flatMap(logisticsAcceptanceRepository::findById).map(b -> modelMapper.map(b, LogisticsAcceptanceVo.class)).orElse(null))
            .setCustomsAcceptanceId(customsAcceptanceId)
            .setCustomsAcceptanceNo(customsAcceptanceNo)
            .setBuyerId(shipmentOrder.getBuyer() != null ? shipmentOrder.getBuyer().getId() : null)
            .setBuyer(Optional.ofNullable(shipmentOrder.getBuyer()).map(b -> modelMapper.map(b, CompanyVo.class)).orElse(null))
            .setSellerId(shipmentOrder.getSeller() != null ? shipmentOrder.getSeller().getId() : null)
            .setSeller(Optional.ofNullable(shipmentOrder.getSeller()).map(s -> modelMapper.map(s, CompanyVo.class)).orElse(null))
            .setBusinessMode(shipmentOrder.getBusinessMode())
            .setCustomMaster(shipmentOrder.getCustomMaster())
            .setIeCustom(shipmentOrder.getIeCustom());
    }
}
