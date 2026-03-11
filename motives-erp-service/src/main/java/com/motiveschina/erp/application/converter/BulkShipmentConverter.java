package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.customs.sas.SasNptsEmlHeadRepository;
import com.motiveschina.erp.domain.customs.export.CusExpDecRepository;
import com.motiveschina.erp.domain.customs.export.CusExpRequestRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BulkShipmentConverter {

    private final DeliveryRequestRepository deliveryRequestRepository;
    private final DeliveryBookingRepository deliveryBookingRepository;
    private final CusExpRequestRepository cusExpRequestRepository;
    private final CusExpDecRepository cusExpDecRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionReportRepository productionReportRepository;
    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;
    private final ModelMapper modelMapper;

    public BulkShipmentDto toDto(BulkShipment shipment) {
        if (shipment == null) return null;
        var outbound = shipment.getOutboundFactory();
        var taking = shipment.getTakingFactory();
        // 优先用持久化的手册工厂；未持久化（如旧数据）时从关联的加贸手册带出
        var emlFactory = shipment.getEmlFactory();
        if (emlFactory == null && shipment.getEmlHead() != null) {
            emlFactory = shipment.getEmlHead().getFactory();
        }
        var dto = modelMapper.map(shipment, BulkShipmentDto.class)
            .setOutboundFactoryId(outbound != null ? outbound.getId() : null)
            .setOutboundFactory(Optional.ofNullable(outbound).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setTakingFactoryId(taking != null ? taking.getId() : null)
            .setTakingFactory(Optional.ofNullable(taking).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setEmlFactoryId(emlFactory != null ? emlFactory.getId() : null)
            .setEmlFactory(Optional.ofNullable(emlFactory).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setDeliveryRequest(Optional.ofNullable(shipment.getDeliveryRequestId()).flatMap(deliveryRequestRepository::findById).map(d -> modelMapper.map(d, DeliveryRequestVo.class)).orElse(null))
            .setDeliveryBooking(Optional.ofNullable(shipment.getDeliveryBookingId()).flatMap(deliveryBookingRepository::findById).map(d -> modelMapper.map(d, DeliveryBookingVo.class)).orElse(null))
            .setCusExpRequest(Optional.ofNullable(shipment.getCusExpRequestId()).flatMap(cusExpRequestRepository::findById).map(c -> modelMapper.map(c, CusExpRequestVo.class)).orElse(null))
            .setCusExpDec(Optional.ofNullable(shipment.getCusExpDecId()).flatMap(cusExpDecRepository::findById).map(c -> modelMapper.map(c, CusExpDecVo.class)).orElse(null));

        if (shipment.getProductionScheduleId() != null) {
            var schedule = productionScheduleRepository.findById(shipment.getProductionScheduleId()).orElse(null);
            if (schedule != null) {
                var scheduleVo = modelMapper.map(schedule, ProductionScheduleVo.class);
                var producedQty = productionReportRepository.findByScheduleId(schedule.getId()).stream()
                    .mapToInt(report -> report.getPackagingQuantity() != null ? report.getPackagingQuantity() : 0)
                    .sum();
                scheduleVo.setProducedQty(producedQty);
                dto.setProductionSchedule(scheduleVo);
            }
        }

        if (shipment.getEmlHead() != null) {
            dto.setEmlHeadId(shipment.getEmlHead().getId());
            var emlVo = new SasNptsEmlHeadVo();
            emlVo.setId(shipment.getEmlHead().getId());
            emlVo.setEmlNo(shipment.getEmlHead().getEmlNo());
            emlVo.setEmlType(shipment.getEmlHead().getEmlType());
            emlVo.setBizopEtpsNm(shipment.getEmlHead().getBizopEtpsNm());
            dto.setEmlHead(emlVo);
        }

        return dto;
    }
}
