package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialDevRequestDto;
import com.motiveschina.erp.application.model.vo.MaterialDevApplyVo;
import com.motiveschina.erp.domain.material.develop.MaterialDevApply;
import com.motiveschina.erp.domain.material.develop.MaterialDevRequest;
import com.motiveschina.erp.domain.material.develop.MaterialDevRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialDevRequestConverter {

    private final MaterialDevRequestRepository materialDevRequestRepository;
    private final CustomerConverter customerConverter;
    private final MaterialConverter materialConverter;

    public Optional<MaterialDevRequestDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialDevRequestRepository.findById(id).map(this::toDto);
    }

    public MaterialDevRequestDto toDto(MaterialDevRequest request) {
        if (request == null) {
            return null;
        }
        var apply = request.getApply();
        return MaterialDevRequestDto.builder()
            .id(request.getId())
            .version(request.getVersion())
            .applyId(apply != null ? apply.getId() : null)
            .applyVo(apply != null ? toApplyVo(apply) : null)
            .category(request.getCategory())
            .customerId(request.getCustomer() != null ? request.getCustomer().getId() : null)
            .customer(customerConverter.toVo(request.getCustomer() != null ? request.getCustomer().getId() : null).orElse(null))
            .styleNo(request.getStyleNo())
            .status(request.getStatus())
            .developmentStartDate(request.getDevelopmentStartDate())
            .developmentCompletedDate(request.getDevelopmentCompletedDate())
            .completedMaterialId(request.getCompletedMaterial() != null ? request.getCompletedMaterial().getId() : null)
            .completedMaterial(materialConverter.toVo(request.getCompletedMaterial() != null ? request.getCompletedMaterial().getId() : null).orElse(null))
            .remark(request.getRemark())
            .createAt(request.getCreateAt())
            .updateAt(request.getUpdateAt())
            .build();
    }

    private MaterialDevApplyVo toApplyVo(MaterialDevApply apply) {
        if (apply == null) return null;
        return MaterialDevApplyVo.builder()
            .id(apply.getId())
            .no(apply.getNo())
            .category(apply.getCategory())
            .customer(customerConverter.toVo(apply.getCustomer() != null ? apply.getCustomer().getId() : null).orElse(null))
            .description(apply.getDescription())
            .styleNo(apply.getStyleNo())
            .requiredDeliveryDate(apply.getRequiredDeliveryDate())
            .status(apply.getStatus())
            .remark(apply.getRemark())
            .build();
    }
}
