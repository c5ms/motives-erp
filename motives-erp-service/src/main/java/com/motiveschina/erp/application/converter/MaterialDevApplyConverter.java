package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialDevApplyDto;
import com.motiveschina.erp.domain.material.develop.MaterialDevApply;
import com.motiveschina.erp.domain.material.develop.MaterialDevApplyRepository;
import com.motiveschina.erp.domain.material.develop.MaterialDevRequestRepository;
import com.motiveschina.erp.domain.shared.no.No;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialDevApplyConverter {

    private final MaterialDevApplyRepository materialDevApplyRepository;
    private final MaterialDevRequestRepository materialDevRequestRepository;
    private final CustomerConverter customerConverter;
    private final MaterialConverter materialConverter;

    public Optional<MaterialDevApplyDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialDevApplyRepository.findById(id).map(this::toDto);
    }

    public Optional<MaterialDevApplyDto> toDtoByNo(No no) {
        return materialDevApplyRepository.findByNo(no).map(this::toDto);
    }

    public MaterialDevApplyDto toDto(MaterialDevApply apply) {
        if (apply == null) {
            return null;
        }
        var dto = MaterialDevApplyDto.builder()
            .id(apply.getId())
            .version(apply.getVersion())
            .no(apply.getNo())
            .category(apply.getCategory())
            .customerId(apply.getCustomer() != null ? apply.getCustomer().getId() : null)
            .customer(customerConverter.toVo(apply.getCustomer() != null ? apply.getCustomer().getId() : null).orElse(null))
            .description(apply.getDescription())
            .styleNo(apply.getStyleNo())
            .requiredDeliveryDate(apply.getRequiredDeliveryDate())
            .status(apply.getStatus())
            .remark(apply.getRemark())
            .createAt(apply.getCreateAt())
            .updateAt(apply.getUpdateAt())
            .build();
        materialDevRequestRepository.findByApplyId(apply.getId()).ifPresent(request -> {
            if (request.getCompletedMaterial() != null) {
                dto.setCompletedMaterialId(request.getCompletedMaterial().getId());
                dto.setCompletedMaterial(materialConverter.toVo(request.getCompletedMaterial().getId()).orElse(null));
            }
        });
        return dto;
    }
}
