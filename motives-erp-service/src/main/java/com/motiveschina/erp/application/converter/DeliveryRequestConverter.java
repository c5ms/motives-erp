package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DeliveryRequestDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.DeliveryBookingVo;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.customs.declaration.CustomsDeclarationRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.core.model.DeliveryGoodType;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DeliveryRequestConverter {

    private final BulkShipmentRepository bulkShipmentRepository;
    private final DeliveryBookingRepository deliveryBookingRepository;
    private final CustomsDeclarationRepository customsDeclarationRepository;
    private final CompanyRepository companyRepository;
    private final ModelMapper modelMapper;


    public DeliveryRequestDto toDto(DeliveryRequest request) {
        if (request == null) return null;
        var bulks = bulkShipmentRepository.findByDeliveryRequestId(request.getId());
        Long firstBulkShipmentId = null;
        String bulkShipmentNo = null;
        for (BulkShipment s : bulks) {
            firstBulkShipmentId = s.getId();
            bulkShipmentNo = s.getInvoiceNo();
            break;
        }
        String invoiceNo;
        if (request.getGoodType() == DeliveryGoodType.MATERIAL) {
            invoiceNo = request.getInvoiceNo();
        } else {
            var invoiceNos = request.getInvoiceNos();
            invoiceNo = (invoiceNos != null && !invoiceNos.isEmpty())
                ? String.join("/", invoiceNos) : null;
        }
        var deliveryBookingId = request.getDeliveryBookingId();
        var customsDeclarationId = request.getCustomsDeclarationId();
        var customsDeclarationNo = Optional.ofNullable(customsDeclarationId)
            .flatMap(customsDeclarationRepository::findById)
            .map(d -> d.getNo() != null ? d.getNo().toString() : null)
            .orElse(null);
        return modelMapper.map(request, DeliveryRequestDto.class)
            .setDeliveryType(request.getGoodType())
            .setTradeMode(request.getTradeMode())
            .setCustomerVo(Optional.ofNullable(request.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setNo(request.getNo() != null ? request.getNo().toString() : null)
            .setBulkShipmentId(firstBulkShipmentId)
            .setBulkShipmentNo(bulkShipmentNo)
            .setInvoiceNo(invoiceNo)
            .setDeliveryOrderId(deliveryBookingId)
            .setDeliveryBookingVo(Optional.ofNullable(deliveryBookingId).flatMap(deliveryBookingRepository::findById).map(b -> modelMapper.map(b, DeliveryBookingVo.class)).orElse(null))
            .setCustomsDeclarationId(customsDeclarationId)
            .setCustomsDeclarationNo(customsDeclarationNo)
            .setBuyerId(request.getBuyer() != null ? request.getBuyer().getId() : null)
            .setBuyer(Optional.ofNullable(request.getBuyer()).map(b -> modelMapper.map(b, CompanyVo.class)).orElse(null))
            .setSellerId(request.getSeller() != null ? request.getSeller().getId() : null)
            .setSeller(Optional.ofNullable(request.getSeller()).map(s -> modelMapper.map(s, CompanyVo.class)).orElse(null))
            .setBusinessMode(request.getBusinessMode());
    }
}
