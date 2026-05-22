package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ExportOrderDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.LogisticsAcceptanceVo;
import com.motiveschina.erp.application.model.vo.ShipmentOrderVo;
import com.motiveschina.erp.domain.shipment.customs.CustomsAcceptanceRepository;
import com.motiveschina.erp.domain.shipment.logistics.LogisticsAcceptanceRepository;
import com.motiveschina.erp.domain.shipment.order.ExportOrder;
import com.motiveschina.erp.domain.core.model.GoodType;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ExportOrderConverter {

    private final LogisticsAcceptanceRepository logisticsAcceptanceRepository;
    private final CustomsAcceptanceRepository customsAcceptanceRepository;
    private final ModelMapper modelMapper;


    public ExportOrderDto toDto(ExportOrder exportOrder) {
        if (exportOrder == null) return null;
        String invoiceNo;
        if (exportOrder.getGoodType() == GoodType.MATERIAL) {
            invoiceNo = exportOrder.getInvoiceNo();
        } else {
            var invoiceNos = exportOrder.getInvoiceNos();
            invoiceNo = (invoiceNos != null && !invoiceNos.isEmpty())
                ? String.join("/", invoiceNos) : null;
        }
        var logisticsAcceptanceId = exportOrder.getLogisticsAcceptanceId();
        var customsAcceptanceId = exportOrder.getCustomsAcceptanceId();
        var customsAcceptanceNo = Optional.ofNullable(customsAcceptanceId)
            .flatMap(customsAcceptanceRepository::findById)
            .map(d -> d.getNo() != null ? d.getNo().toString() : null)
            .orElse(null);
        return modelMapper.map(exportOrder, ExportOrderDto.class)
            .setDeliveryType(exportOrder.getGoodType())
            .setCustomerVo(Optional.ofNullable(exportOrder.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setShipmentOrderId(exportOrder.getShipmentOrder() != null ? exportOrder.getShipmentOrder().getId() : null)
            .setShipmentOrderVo(buildShipmentOrderVo(exportOrder.getShipmentOrder()))
            .setNo(exportOrder.getNo() != null ? exportOrder.getNo().toString() : null)
            .setInvoiceNo(invoiceNo)
            .setDeliveryOrderId(logisticsAcceptanceId)
            .setLogisticsAcceptanceVo(Optional.ofNullable(logisticsAcceptanceId).flatMap(logisticsAcceptanceRepository::findById).map(b -> modelMapper.map(b, LogisticsAcceptanceVo.class)).orElse(null))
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
        vo.setCustomerShortName(shipmentOrder.getCustomer() != null ? shipmentOrder.getCustomer().getShortName() : null);
        return vo;
    }
}
