package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPreparationDto;
import com.motiveschina.erp.application.model.dto.MaterialPreparationItemDto;
import com.motiveschina.erp.application.model.vo.MaterialPreparationVo;
import com.motiveschina.erp.domain.order.MaterialPreparation;
import com.motiveschina.erp.domain.order.MaterialPreparationItem;
import com.motiveschina.erp.domain.order.MaterialPreparationItemRepository;
import com.motiveschina.erp.domain.order.MaterialPreparationRepository;
import com.motiveschina.erp.domain.shared.no.No;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPreparationConverter {

    private final MaterialPreparationRepository materialPreparationRepository;
    private final MaterialPreparationItemRepository materialPreparationItemRepository;
    private final CustomerConverter customerConverter;
    private final MaterialConverter materialConverter;
    private final SupplierConverter supplierConverter;

    public Optional<MaterialPreparationDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPreparationRepository.findById(id).map(this::toDto);
    }

    public Optional<MaterialPreparationDto> toDtoByNo(No no) {
        return materialPreparationRepository.findByNo(no).map(this::toDto);
    }

    public MaterialPreparationDto toDto(MaterialPreparation preparation) {
        if (preparation == null) {
            return null;
        }
        return MaterialPreparationDto.builder()
            .id(preparation.getId())
            .version(preparation.getVersion())
            .no(preparation.getNo())
            .customerId(preparation.getCustomer() != null ? preparation.getCustomer().getId() : null)
            .customer(customerConverter.toVo(preparation.getCustomer() != null ? preparation.getCustomer().getId() : null).orElse(null))
            .styleNo(preparation.getStyleNo())
            .season(preparation.getSeason())
            .category(preparation.getCategory())
            .purpose(preparation.getPurpose())
            .status(preparation.getStatus())
            .remark(preparation.getRemark())
            .items(toItemDtos(preparation.getItems()))
            .createAt(preparation.getCreateAt())
            .updateAt(preparation.getUpdateAt())
            .build();
    }

    private List<MaterialPreparationItemDto> toItemDtos(List<MaterialPreparationItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream().map(this::toItemDto).toList();
    }

    public MaterialPreparationItemDto toItemDto(MaterialPreparationItem item) {
        if (item == null) {
            return null;
        }
        return MaterialPreparationItemDto.builder()
            .id(item.getId())
            .category(item.getCategory())
            .materialId(item.getMaterial() != null ? item.getMaterial().getId() : null)
            .material(materialConverter.toVo(item.getMaterial() != null ? item.getMaterial().getId() : null).orElse(null))
            .supplierId(item.getSupplier() != null ? item.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(item.getSupplier() != null ? item.getSupplier().getId() : null).orElse(null))
            .color(item.getColor())
            .size(item.getSize())
            .quantity(item.getQuantity())
            .remark(item.getRemark())
            .build();
    }

    public Optional<MaterialPreparationVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPreparationRepository.findById(id).map(this::toVo);
    }

    public MaterialPreparationVo toVo(MaterialPreparation preparation) {
        if (preparation == null) {
            return null;
        }
        return MaterialPreparationVo.builder()
            .id(preparation.getId())
            .no(preparation.getNo())
            .styleNo(preparation.getStyleNo())
            .season(preparation.getSeason())
            .category(preparation.getCategory())
            .purpose(preparation.getPurpose())
            .status(preparation.getStatus())
            .build();
    }
}


