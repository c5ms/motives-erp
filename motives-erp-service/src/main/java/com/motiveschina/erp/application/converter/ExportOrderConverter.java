package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ExportOrderDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.ShipmentOrderVo;
import com.motiveschina.erp.domain.shipment.exp.ExportOrder;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBooking;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ExportOrderConverter {

    private final ModelMapper modelMapper;

    public ExportOrderDto toDto(ExportOrder exportOrder) {
        if (exportOrder == null) return null;
        var shipmentOrder = exportOrder.getShipmentOrder();
        var booking = shipmentOrder != null ? shipmentOrder.getBooking() : null;
        var invoiceNo = shipmentOrder != null ? shipmentOrder.getInvoiceNo() : null;
        var deliveryDate = shipmentOrder != null ? shipmentOrder.getDeliveryDate() : null;
        var portOfLoading = booking != null ? booking.getPortOfLoading() : null;
        var portOfDestination = booking != null ? booking.getPortOfDestination() : null;
        return modelMapper.map(exportOrder, ExportOrderDto.class)
            .setDeliveryType(exportOrder.getGoodType())
            .setCustomerVo(Optional.ofNullable(exportOrder.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setShipmentOrderId(shipmentOrder != null ? shipmentOrder.getId() : null)
            .setShipmentOrderVo(buildShipmentOrderVo(shipmentOrder, booking))
            .setNo(exportOrder.getNo() != null ? exportOrder.getNo().toString() : null)
            .setInvoiceNo(invoiceNo)
            .setDeliveryDate(deliveryDate)
            .setPortOfLoading(portOfLoading)
            .setPortOfDestination(portOfDestination)
            .setBuyerId(exportOrder.getBuyer() != null ? exportOrder.getBuyer().getId() : null)
            .setBuyer(Optional.ofNullable(exportOrder.getBuyer()).map(b -> modelMapper.map(b, CompanyVo.class)).orElse(null))
            .setSellerId(exportOrder.getSeller() != null ? exportOrder.getSeller().getId() : null)
            .setSeller(Optional.ofNullable(exportOrder.getSeller()).map(s -> modelMapper.map(s, CompanyVo.class)).orElse(null))
            .setBusinessMode(exportOrder.getBusinessMode())
            .setCustomMaster(exportOrder.getCustomMaster())
            .setIeCustom(exportOrder.getIeCustom());
    }

    private ShipmentOrderVo buildShipmentOrderVo(com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder shipmentOrder, ShipmentBooking booking) {
        if (shipmentOrder == null) return null;
        ShipmentOrderVo vo = new ShipmentOrderVo();
        vo.setId(shipmentOrder.getId());
        vo.setNo(shipmentOrder.getNo() != null ? shipmentOrder.getNo().toString() : null);
        vo.setLoadingNo(shipmentOrder.getLoadingNo());
        vo.setCustomerId(shipmentOrder.getBuyerCustomer() != null ? shipmentOrder.getBuyerCustomer().getId() : null);
        vo.setCustomerShortName(shipmentOrder.getBuyerCustomer() != null ? shipmentOrder.getBuyerCustomer().getShortName() : null);
        vo.setCustomerName(shipmentOrder.getBuyerCustomer() != null ? shipmentOrder.getBuyerCustomer().getName() : null);
        vo.setInvoiceNo(shipmentOrder.getInvoiceNo());
        vo.setReceiveFactoryId(shipmentOrder.getConsigneeFactory() != null ? shipmentOrder.getConsigneeFactory().getId() : null);
        vo.setReceiveFactoryName(shipmentOrder.getConsigneeFactory() != null ? shipmentOrder.getConsigneeFactory().getName() : null);
        if (booking != null) {
            vo.setDeliveryDate(shipmentOrder != null ? shipmentOrder.getDeliveryDate() : null);
            vo.setPortOfLoading(booking.getPortOfLoading());
            vo.setPortOfDestination(booking.getPortOfDestination());
            vo.setTransportType(booking.getTransportType());
            vo.setConsignee(booking.getConsignee());
            vo.setContainerType(booking.getContainerType());
            vo.setContainerQuantity(booking.getContainerQuantity());
        }
        return vo;
    }
}
