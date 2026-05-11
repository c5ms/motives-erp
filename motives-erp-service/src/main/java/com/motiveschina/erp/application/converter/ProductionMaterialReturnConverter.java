package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ProductionMaterialRequestDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReturnDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequest;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductionMaterialReturnConverter {

    private final BulkOrderRepository bulkOrderRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionReportRepository productionReportRepository;
    private final ModelMapper modelMapper;

    public ProductionMaterialReturnDto toDto(ProductionMaterialReturn returnDoc) {
        if (returnDoc == null) return null;
        var dto = new ProductionMaterialReturnDto()
            .setId(returnDoc.getId())
            .setVersion(returnDoc.getVersion())
            .setNo(returnDoc.getNo())
            .setFactoryId(returnDoc.getFactory() != null ? returnDoc.getFactory().getId() : null)
            .setFactory(Optional.ofNullable(returnDoc.getFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setCustomerId(returnDoc.getCustomer() != null ? returnDoc.getCustomer().getId() : null)
            .setCustomer(Optional.ofNullable(returnDoc.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setBulkOrderId(returnDoc.getBulkOrderId())
            .setBulkOrder(Optional.ofNullable(returnDoc.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setCreateAt(returnDoc.getCreateAt())
            .setUpdateAt(returnDoc.getUpdateAt())
            .setStatus(returnDoc.getStatus());

        if (returnDoc.getProductionScheduleId() != null) {
            var schedule = productionScheduleRepository.findById(returnDoc.getProductionScheduleId()).orElse(null);
            if (schedule != null) {
                var scheduleVo = modelMapper.map(schedule, ProductionScheduleVo.class);
                var producedQty = productionReportRepository.findBySchedule_Id(schedule.getId()).stream()
                    .mapToInt(r -> r.getPackagingQuantity() != null ? r.getPackagingQuantity() : 0)
                    .sum();
                scheduleVo.setProducedQty(producedQty);
                dto.setProductionSchedule(scheduleVo);
            }
        }
        return dto;
    }

    public ProductionMaterialRequestDto toRequestDto(ProductionMaterialRequest request) {
        if (request == null) return null;
        return new ProductionMaterialRequestDto()
            .setId(request.getId())
            .setMaterialId(request.getMaterial() != null ? request.getMaterial().getId() : null)
            .setMaterial(Optional.ofNullable(request.getMaterial()).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setProductionDemandQty(request.getProductionDemandQty())
            .setReceivedQty(request.getReceivedQty())
            .setExpectedConsumeQty(request.getExpectedConsumeQty())
            .setExpectedRemainQty(request.getExpectedRemainQty())
            .setActualRemainQty(request.getActualRemainQty())
            .setActualConsumeQty(request.getActualConsumeQty())
            .setBusinessRemark(request.getBusinessRemark())
            .setFactoryRemark(request.getFactoryRemark())
            .setPurpose(request.getBulkMaterial() != null ? request.getBulkMaterial().getPurpose() : 
                       (request.getVasBomItem() != null ? request.getVasBomItem().getPurpose() : null));
    }
}
