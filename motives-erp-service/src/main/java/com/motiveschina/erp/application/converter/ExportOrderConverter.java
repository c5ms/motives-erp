package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.actions.ExportOrderAction;
import com.motiveschina.erp.application.model.dto.ExportOrderDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.BulkShipmentOrderVo;
import com.motiveschina.erp.domain.shipment.brokerage.ExportOrder;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipmentOrder;
import com.motiveschina.erp.domain.shipment.brokerage.ShipmentBooking;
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
        var bulkShipmentOrder = exportOrder.getBulkShipmentOrder();
        var booking = bulkShipmentOrder != null ? bulkShipmentOrder.getBooking() : null;
        var invoiceNo = bulkShipmentOrder != null ? bulkShipmentOrder.getInvoiceNo() : null;
        var portOfLoading = booking != null ? booking.getPortOfLoading() : null;
        var portOfDestination = booking != null ? booking.getPortOfDestination() : null;
        return modelMapper.map(exportOrder, ExportOrderDto.class)
            .setDeliveryType(exportOrder.getGoodType())
            .setBulkShipmentOrderId(bulkShipmentOrder != null ? bulkShipmentOrder.getId() : null)
            .setBulkShipmentOrderVo(buildBulkShipmentOrderVo(bulkShipmentOrder, booking))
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

    private BulkShipmentOrderVo buildBulkShipmentOrderVo(BulkShipmentOrder bulkShipmentOrder, ShipmentBooking booking) {
        if (bulkShipmentOrder == null) return null;
        BulkShipmentOrderVo vo = new BulkShipmentOrderVo();
        vo.setId(bulkShipmentOrder.getId());
        vo.setNo(bulkShipmentOrder.getNo() != null ? bulkShipmentOrder.getNo().toString() : null);
        vo.setLoadingNo(bulkShipmentOrder.getLoadingNo());
        vo.setCompanyId(bulkShipmentOrder.getCompany() != null ? bulkShipmentOrder.getCompany().getId() : null);
        vo.setCompanyShortName(bulkShipmentOrder.getCompany() != null ? bulkShipmentOrder.getCompany().getShortName() : null);
        vo.setOverseasBuyerCompanyId(bulkShipmentOrder.getOverseasBuyerCompany() != null ? bulkShipmentOrder.getOverseasBuyerCompany().getId() : null);
        vo.setOverseasBuyerCompanyShortName(bulkShipmentOrder.getOverseasBuyerCompany() != null ? bulkShipmentOrder.getOverseasBuyerCompany().getShortName() : null);
        vo.setCustomerId(bulkShipmentOrder.getCustomer() != null ? bulkShipmentOrder.getCustomer().getId() : null);
        vo.setCustomerShortName(bulkShipmentOrder.getCustomer() != null ? bulkShipmentOrder.getCustomer().getShortName() : null);
        vo.setInvoiceNo(bulkShipmentOrder.getInvoiceNo());
        vo.setShipmentDate(bulkShipmentOrder.getShipmentDate());
        vo.setStatus(bulkShipmentOrder.getStatus());
        return vo;
    }
}
