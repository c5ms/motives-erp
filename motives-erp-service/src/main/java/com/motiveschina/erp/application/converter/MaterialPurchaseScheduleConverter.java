package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseScheduleDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseContractVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractRepository;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialPurchaseScheduleConverter {

    private final ModelMapper modelMapper;

    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;

    public Optional<MaterialPurchaseScheduleDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseScheduleRepository.findById(id).map(this::toDto);
    }

    public MaterialPurchaseScheduleDto toDto(MaterialPurchaseSchedule purchaseSchedule) {
        if (purchaseSchedule == null) {
            return null;
        }

        return modelMapper.map(purchaseSchedule, MaterialPurchaseScheduleDto.class)
            .setMaterial(modelMapper.map(purchaseSchedule.getMaterial(), MaterialVo.class))
            .setBulkOrder(Optional.ofNullable(purchaseSchedule.getBulkOrderId())
                .flatMap(bulkOrderRepository::findById)
                .map((element) -> modelMapper.map(element, BulkOrderVo.class))
                .orElse(null))
            .setPurchaseOrder(Optional.ofNullable(purchaseSchedule.getPurchaseOrderId())
                .flatMap(materialPurchaseOrderRepository::findById)
                .map((element) -> modelMapper.map(element, MaterialPurchaseOrderVo.class))
                .orElse(null))
            .setStyleId(purchaseSchedule.getStyle() != null ? purchaseSchedule.getStyle().getId() : null)
            .setStyle(Optional.ofNullable(purchaseSchedule.getStyle()).map(s -> modelMapper.map(s, StyleVo.class)).orElse(null));
    }

}
