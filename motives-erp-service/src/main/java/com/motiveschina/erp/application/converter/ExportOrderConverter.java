package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.actions.ExportOrderAction;
import com.motiveschina.erp.application.model.dto.ExportOrderDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ShipmentOrderVo;
import com.motiveschina.erp.domain.shipment.exp.ExportOrder;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBooking;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ExportOrderConverter {

    private final ModelMapper modelMapper;
    private final ActionManager actionManager;

    public ExportOrderDto toDto(ExportOrder exportOrder) {
        if (exportOrder == null) return null;
        var shipmentOrder = exportOrder.getShipmentOrder();
        var booking = shipmentOrder != null ? shipmentOrder.getBooking() : null;
        var invoiceNo = shipmentOrder != null ? shipmentOrder.getInvoiceNo() : null;
        var portOfLoading = booking != null ? booking.getPortOfLoading() : null;
        var portOfDestination = booking != null ? booking.getPortOfDestination() : null;
        return modelMapper.map(exportOrder, ExportOrderDto.class)
            .setDeliveryType(exportOrder.getGoodType())
            .setShipmentOrderId(shipmentOrder != null ? shipmentOrder.getId() : null)
            .setShipmentOrderVo(buildShipmentOrderVo(shipmentOrder, booking))
            .setNo(exportOrder.getNo() != null ? exportOrder.getNo().toString() : null)
            .setInvoiceNo(invoiceNo)
            .setExportDate(exportOrder.getExportDate())
            .setPortOfLoading(portOfLoading)
            .setPortOfDestination(portOfDestination)
            .setBuyerType(exportOrder.getBuyerType())
            .setBuyerCustomerId(exportOrder.getBuyerCustomer() != null ? exportOrder.getBuyerCustomer().getId() : null)
            .setBuyerCustomerVo(Optional.ofNullable(exportOrder.getBuyerCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setFinalCustomerId(exportOrder.getFinalCustomer() != null ? exportOrder.getFinalCustomer().getId() : null)
            .setFinalCustomerVo(Optional.ofNullable(exportOrder.getFinalCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setBuyerCompanyId(exportOrder.getBuyerCompany() != null ? exportOrder.getBuyerCompany().getId() : null)
            .setBuyerCompanyVo(Optional.ofNullable(exportOrder.getBuyerCompany()).map(c -> modelMapper.map(c, CompanyVo.class)).orElse(null))
            .setBuyerFactoryId(exportOrder.getBuyerFactory() != null ? exportOrder.getBuyerFactory().getId() : null)
            .setBuyerFactoryVo(Optional.ofNullable(exportOrder.getBuyerFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setSellerId(exportOrder.getSeller() != null ? exportOrder.getSeller().getId() : null)
            .setSeller(Optional.ofNullable(exportOrder.getSeller()).map(s -> modelMapper.map(s, CompanyVo.class)).orElse(null))
            .setBusinessMode(exportOrder.getBusinessMode())
            .setCustomMaster(exportOrder.getCustomMaster())
            .setIeCustom(exportOrder.getIeCustom())
            .setAction(actionManager.getPermission(exportOrder, ExportOrderAction.class));
    }

    private ShipmentOrderVo buildShipmentOrderVo(com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder shipmentOrder, ShipmentBooking booking) {
        if (shipmentOrder == null) return null;
        ShipmentOrderVo vo = new ShipmentOrderVo();
        vo.setId(shipmentOrder.getId());
        vo.setNo(shipmentOrder.getNo() != null ? shipmentOrder.getNo().toString() : null);
        vo.setLoadingNo(shipmentOrder.getLoadingNo());
        vo.setCompanyId(shipmentOrder.getCompany() != null ? shipmentOrder.getCompany().getId() : null);
        vo.setCompanyShortName(shipmentOrder.getCompany() != null ? shipmentOrder.getCompany().getShortName() : null);
        vo.setBuyerType(shipmentOrder.getBuyerType());
        vo.setBuyerCustomerId(shipmentOrder.getBuyerCustomer() != null ? shipmentOrder.getBuyerCustomer().getId() : null);
        vo.setBuyerCustomerShortName(shipmentOrder.getBuyerCustomer() != null ? shipmentOrder.getBuyerCustomer().getShortName() : null);
        vo.setBuyerCompanyId(shipmentOrder.getBuyerCompany() != null ? shipmentOrder.getBuyerCompany().getId() : null);
        vo.setBuyerCompanyShortName(shipmentOrder.getBuyerCompany() != null ? shipmentOrder.getBuyerCompany().getShortName() : null);
        vo.setBuyerFactoryId(shipmentOrder.getBuyerFactory() != null ? shipmentOrder.getBuyerFactory().getId() : null);
        vo.setBuyerFactoryName(shipmentOrder.getBuyerFactory() != null ? shipmentOrder.getBuyerFactory().getName() : null);
        vo.setConsigneeType(shipmentOrder.getConsigneeType());
        vo.setConsigneeCustomerId(shipmentOrder.getConsigneeCustomer() != null ? shipmentOrder.getConsigneeCustomer().getId() : null);
        vo.setConsigneeCustomerShortName(shipmentOrder.getConsigneeCustomer() != null ? shipmentOrder.getConsigneeCustomer().getShortName() : null);
        vo.setConsigneeFactoryId(shipmentOrder.getConsigneeFactory() != null ? shipmentOrder.getConsigneeFactory().getId() : null);
        vo.setConsigneeFactoryName(shipmentOrder.getConsigneeFactory() != null ? shipmentOrder.getConsigneeFactory().getName() : null);
        vo.setGoodType(shipmentOrder.getGoodType());
        vo.setInvoiceNo(shipmentOrder.getInvoiceNo());
        vo.setExportDate(shipmentOrder.getShipmentDate());
        vo.setStatus(shipmentOrder.getStatus());
        if (booking != null) {
            vo.setPortOfLoading(booking.getPortOfLoading());
            vo.setPortOfDestination(booking.getPortOfDestination());
            vo.setTransportType(booking.getTransportType());
        }
        return vo;
    }
}
