package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ExportOrderDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.ShipmentOrderVo;
import com.motiveschina.erp.domain.shipment.customs.CustomsAcceptanceRepository;
import com.motiveschina.erp.domain.shipment.exp.ExportOrder;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ExportOrderConverter {

    private final CustomsAcceptanceRepository customsAcceptanceRepository;
    private final ModelMapper modelMapper;


    public ExportOrderDto toDto(ExportOrder exportOrder) {
        if (exportOrder == null) return null;
        var shipmentOrder = exportOrder.getShipmentOrder();
        var invoiceNo = shipmentOrder != null ? shipmentOrder.getInvoiceNo() : null;
        var deliveryDate = shipmentOrder != null ? shipmentOrder.getDeliveryDate() : null;
        var portOfLoading = shipmentOrder != null ? shipmentOrder.getPortOfLoading() : null;
        var portOfDestination = shipmentOrder != null ? shipmentOrder.getPortOfDestination() : null;
        var customsAcceptanceId = exportOrder.getCustomsAcceptanceId();
        var customsAcceptanceNo = Optional.ofNullable(customsAcceptanceId)
            .flatMap(customsAcceptanceRepository::findById)
            .map(d -> d.getNo() != null ? d.getNo().toString() : null)
            .orElse(null);
        return modelMapper.map(exportOrder, ExportOrderDto.class)
            .setDeliveryType(exportOrder.getGoodType())
            .setCustomerVo(Optional.ofNullable(exportOrder.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setShipmentOrderId(shipmentOrder != null ? shipmentOrder.getId() : null)
            .setShipmentOrderVo(buildShipmentOrderVo(shipmentOrder))
            .setNo(exportOrder.getNo() != null ? exportOrder.getNo().toString() : null)
            .setInvoiceNo(invoiceNo)
            .setDeliveryDate(deliveryDate)
            .setPortOfLoading(portOfLoading)
            .setPortOfDestination(portOfDestination)
            .setCustomsAcceptanceId(customsAcceptanceId)
            .setCustomsAcceptanceNo(customsAcceptanceNo)
            .setBuyerId(exportOrder.getBuyer() != null ? exportOrder.getBuyer().getId() : null)
            .setBuyer(Optional.ofNullable(exportOrder.getBuyer()).map(b -> modelMapper.map(b, CompanyVo.class)).orElse(null))
            .setSellerId(exportOrder.getSeller() != null ? exportOrder.getSeller().getId() : null)
            .setSeller(Optional.ofNullable(exportOrder.getSeller()).map(s -> modelMapper.map(s, CompanyVo.class)).orElse(null))
            .setBusinessMode(exportOrder.getBusinessMode())
            .setCustomMaster(exportOrder.getCustomMaster())
            .setIeCustom(exportOrder.getIeCustom());
    }

    private ShipmentOrderVo buildShipmentOrderVo(com.motiveschina.erp.domain.shipment.order.ShipmentOrder shipmentOrder) {
        if (shipmentOrder == null) return null;
        ShipmentOrderVo vo = new ShipmentOrderVo();
        vo.setId(shipmentOrder.getId());
        vo.setNo(shipmentOrder.getNo() != null ? shipmentOrder.getNo().toString() : null);
        vo.setLoadingNo(shipmentOrder.getLoadingNo());
        vo.setCustomerId(shipmentOrder.getCustomer() != null ? shipmentOrder.getCustomer().getId() : null);
        vo.setCustomerShortName(shipmentOrder.getCustomer() != null ? shipmentOrder.getCustomer().getShortName() : null);
        vo.setCustomerName(shipmentOrder.getCustomer() != null ? shipmentOrder.getCustomer().getName() : null);
        vo.setInvoiceNo(shipmentOrder.getInvoiceNo());
        vo.setDeliveryDate(shipmentOrder.getDeliveryDate());
        vo.setPortOfLoading(shipmentOrder.getPortOfLoading());
        vo.setPortOfDestination(shipmentOrder.getPortOfDestination());
        vo.setTransportType(shipmentOrder.getTransportType());
        vo.setShipper(shipmentOrder.getShipper());
        vo.setConsignee(shipmentOrder.getConsignee());
        vo.setReceiveFactoryId(shipmentOrder.getReceiveFactory() != null ? shipmentOrder.getReceiveFactory().getId() : null);
        vo.setReceiveFactoryName(shipmentOrder.getReceiveFactory() != null ? shipmentOrder.getReceiveFactory().getName() : null);
        vo.setContainerType(shipmentOrder.getContainerType());
        vo.setContainerQuantity(shipmentOrder.getContainerQuantity());
        return vo;
    }
}
