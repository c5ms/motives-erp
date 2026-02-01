package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialPrepOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseContractVo;
import com.motiveschina.erp.domain.material.prepare.MaterialPrepOrderRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseConverterV2 {

    private final ModelMapper modelMapper;
    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final MaterialPurchaseRepository materialPurchaseRepository;
    private final MaterialPrepOrderRepository materialPrepOrderRepository;

    public Optional<MaterialPurchaseDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseRepository.findById(id).map(this::toDto);
    }

    public MaterialPurchaseDto toDto(MaterialPurchase schedule) {
        if (schedule == null) {
            return null;
        }

        // 使用 ModelMapper 映射基础字段
        MaterialPurchaseDto dto = modelMapper.map(schedule, MaterialPurchaseDto.class);

        dto.setBulkOrder(Optional.ofNullable(schedule.getBulkOrderId())
            .flatMap(bulkOrderRepository::findById)
            .map((element) -> modelMapper.map(element, BulkOrderVo.class))
            .orElse(null));

        dto.setPreparation(Optional.ofNullable(schedule.getPreparationId())
            .flatMap(materialPrepOrderRepository::findById)
            .map((element) -> modelMapper.map(element, MaterialPrepOrderVo.class))
            .orElse(null));

        dto.setContract(Optional.ofNullable(schedule.getContractId())
            .flatMap(materialPurchaseContractRepository::findById)
            .map((element) -> modelMapper.map(element, MaterialPurchaseContractVo.class))
            .orElse(null));

        return dto;
    }

    public Optional<MaterialPurchaseVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseRepository.findById(id).map(this::toVo);
    }

    public MaterialPurchaseVo toVo(MaterialPurchase schedule) {
        if (schedule == null) {
            return null;
        }

        // 使用 ModelMapper 映射基础字段

        return modelMapper.map(schedule, MaterialPurchaseVo.class);
    }

}
