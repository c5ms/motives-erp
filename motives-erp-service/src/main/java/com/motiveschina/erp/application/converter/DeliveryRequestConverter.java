package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DeliveryRequestDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.DeliveryBookingVo;
import com.motiveschina.erp.application.model.vo.DeliveryRequestVo;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DeliveryRequestConverter {

    private final DeliveryRequestRepository deliveryRequestRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final DeliveryBookingRepository deliveryBookingRepository;
    private final CustomerRepository customerRepository;
    private final ModelMapper modelMapper;

    public Optional<DeliveryRequestVo> toVo(Long id) {
        if (id == null) return Optional.empty();
        return deliveryRequestRepository.findById(id).map(this::toVo);
    }

    public DeliveryRequestVo toVo(DeliveryRequest request) {
        if (request == null) return null;
        return modelMapper.map(request, DeliveryRequestVo.class);
    }

    public DeliveryRequestDto toDto(DeliveryRequest request) {
        if (request == null) return null;
        var bulks = bulkShipmentRepository.findByDeliveryRequestId(request.getId());
        Long firstBulkShipmentId = null;
        String bulkShipmentNo = null;
        for (BulkShipment s : bulks) {
            if (firstBulkShipmentId == null) {
                firstBulkShipmentId = s.getId();
                bulkShipmentNo = s.getNo() != null ? s.getNo().toString() : null;
                break;
            }
        }
        var invoiceNos = request.getInvoiceNos();
        var invoiceNosList = invoiceNos != null && !invoiceNos.isEmpty() ? new ArrayList<>(invoiceNos) : null;
        var invoiceNo = invoiceNos != null && !invoiceNos.isEmpty() ? invoiceNos.get(0) : null;
        var customerId = request.getCustomer() != null ? request.getCustomer().getId() : null;
        var deliveryBookingId = request.getDeliveryBookingId();
        return modelMapper.map(request, DeliveryRequestDto.class)
            .setDeliveryType(request.getGoodType())
            .setCustomerVo(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setNo(request.getNo() != null ? request.getNo().toString() : null)
            .setInvoiceNos(invoiceNosList)
            .setBulkShipmentId(firstBulkShipmentId)
            .setBulkShipmentNo(bulkShipmentNo)
            .setInvoiceNo(invoiceNo)
            .setDeliveryOrderId(deliveryBookingId)
            .setDeliveryBookingVo(Optional.ofNullable(deliveryBookingId).flatMap(deliveryBookingRepository::findById).map(b -> modelMapper.map(b, DeliveryBookingVo.class)).orElse(null));
    }
}
