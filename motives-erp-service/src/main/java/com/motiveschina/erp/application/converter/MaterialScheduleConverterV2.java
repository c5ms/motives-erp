package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialScheduleDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialPreparationVo;
import com.motiveschina.erp.application.model.vo.MaterialScheduleVo;
import com.motiveschina.erp.application.model.vo.PurchaseContractVo;
import com.motiveschina.erp.domain.bulk.material.MaterialPreparationRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.purchase.contract.PurchaseContractRepository;
import com.motiveschina.erp.domain.purchase.plan.MaterialSchedule;
import com.motiveschina.erp.domain.purchase.plan.MaterialScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialScheduleConverterV2 {

    private final ModelMapper modelMapper;
    private final BulkOrderRepository bulkOrderRepository;
    private final PurchaseContractRepository purchaseContractRepository;
    private final MaterialScheduleRepository materialScheduleRepository;
    private final MaterialPreparationRepository materialPreparationRepository;

    public Optional<MaterialScheduleDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialScheduleRepository.findById(id).map(this::toDto);
    }

    public MaterialScheduleDto toDto(MaterialSchedule schedule) {
        if (schedule == null) {
            return null;
        }

        // 使用 ModelMapper 映射基础字段
        MaterialScheduleDto dto = modelMapper.map(schedule, MaterialScheduleDto.class);

        dto.setBulkOrder(Optional.ofNullable(schedule.getBulkOrderId())
            .flatMap(bulkOrderRepository::findById)
            .map((element) -> modelMapper.map(element, BulkOrderVo.class))
            .orElse(null));

        dto.setPreparation(Optional.ofNullable(schedule.getPreparationId())
            .flatMap(materialPreparationRepository::findById)
            .map((element) -> modelMapper.map(element, MaterialPreparationVo.class))
            .orElse(null));

        dto.setContract(Optional.ofNullable(schedule.getContractId())
            .flatMap(purchaseContractRepository::findById)
            .map((element) -> modelMapper.map(element, PurchaseContractVo.class))
            .orElse(null));

        return dto;
    }

    public Optional<MaterialScheduleVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialScheduleRepository.findById(id).map(this::toVo);
    }

    public MaterialScheduleVo toVo(MaterialSchedule schedule) {
        if (schedule == null) {
            return null;
        }

        // 使用 ModelMapper 映射基础字段
        MaterialScheduleVo vo = modelMapper.map(schedule, MaterialScheduleVo.class);
        vo.setContract(Optional.ofNullable(schedule.getContractId())
            .flatMap(purchaseContractRepository::findById)
            .map((element) -> modelMapper.map(element, PurchaseContractVo.class))
            .orElse(null));

        return vo;
    }

}
