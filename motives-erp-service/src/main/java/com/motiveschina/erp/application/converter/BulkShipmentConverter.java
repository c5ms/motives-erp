package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BulkShipmentConverter {

    private final DeliveryRequestRepository deliveryRequestRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ModelMapper modelMapper;

    public BulkShipmentDto toDto(BulkShipment shipment) {
        if (shipment == null) return null;
        return modelMapper.map(shipment, BulkShipmentDto.class)
            .setCustomerId(shipment.getCustomer() != null ? shipment.getCustomer().getId() : null)
            .setCustomer(Optional.ofNullable(shipment.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setBulkOrderId(shipment.getBulkOrder() != null ? shipment.getBulkOrder().getId() : null)
            .setBulkOrder(Optional.ofNullable(shipment.getBulkOrder()).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setFactoryId(shipment.getFactory() != null ? shipment.getFactory().getId() : null)
            .setFactory(Optional.ofNullable(shipment.getFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setDeliveryRequest(Optional.ofNullable(shipment.getDeliveryRequestId()).flatMap(deliveryRequestRepository::findById).map(d -> modelMapper.map(d, DeliveryRequestVo.class)).orElse(null))
            .setProductionSchedule(Optional.ofNullable(shipment.getProductionScheduleId()).flatMap(productionScheduleRepository::findById).map(p -> modelMapper.map(p, ProductionScheduleVo.class)).orElse(null));
    }
}
