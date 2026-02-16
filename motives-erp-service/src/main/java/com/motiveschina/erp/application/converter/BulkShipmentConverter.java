package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.DeliveryRequestVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkShipmentConverter {

    private final CustomerRepository customerRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final FactoryRepository factoryRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ModelMapper modelMapper;

    public BulkShipmentDto toDto(BulkShipment shipment) {
        if (shipment == null) return null;
        var customerId = shipment.getCustomer() != null ? shipment.getCustomer().getId() : null;
        var bulkOrderId = shipment.getBulkOrder() != null ? shipment.getBulkOrder().getId() : null;
        var factoryId = shipment.getFactory() != null ? shipment.getFactory().getId() : null;
        return modelMapper.map(shipment, BulkShipmentDto.class)
            .setCustomerId(customerId)
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setBulkOrderId(bulkOrderId)
            .setBulkOrder(Optional.ofNullable(bulkOrderId).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setFactoryId(factoryId)
            .setFactory(Optional.ofNullable(factoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setDeliveryRequest(Optional.ofNullable(shipment.getDeliveryRequestId()).flatMap(deliveryRequestRepository::findById).map(d -> modelMapper.map(d, DeliveryRequestVo.class)).orElse(null))
            .setProductionSchedule(Optional.ofNullable(shipment.getProductionScheduleId()).flatMap(productionScheduleRepository::findById).map(p -> {
            var vo = modelMapper.map(p, ProductionScheduleVo.class);
            vo.setFactory(Optional.ofNullable(p.getFactory()).map(f -> f.getId()).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null));
            vo.setBulkOrder(Optional.ofNullable(p.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null));
            return vo;
        }).orElse(null));
    }
}
