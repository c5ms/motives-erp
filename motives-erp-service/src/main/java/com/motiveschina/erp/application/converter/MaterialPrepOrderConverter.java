package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPrepOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialPrepOrderItemDto;
import com.motiveschina.erp.application.model.vo.MaterialPrepOrderVo;
import com.motiveschina.erp.domain.material.prepare.MaterialPrepOrder;
import com.motiveschina.erp.domain.material.prepare.MaterialPrepOrderItem;
import com.motiveschina.erp.domain.material.prepare.MaterialPrepOrderItemRepository;
import com.motiveschina.erp.domain.material.prepare.MaterialPrepOrderRepository;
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
public class MaterialPrepOrderConverter {

    private final MaterialPrepOrderRepository materialPrepOrderRepository;
    private final MaterialPrepOrderItemRepository materialPrepOrderItemRepository;
    private final CustomerConverter customerConverter;
    private final MaterialConverter materialConverter;
    private final SupplierConverter supplierConverter;

    public Optional<MaterialPrepOrderDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPrepOrderRepository.findById(id).map(this::toDto);
    }

    public Optional<MaterialPrepOrderDto> toDtoByNo(No no) {
        return materialPrepOrderRepository.findByNo(no).map(this::toDto);
    }

    public MaterialPrepOrderDto toDto(MaterialPrepOrder preparation) {
        if (preparation == null) {
            return null;
        }
        return MaterialPrepOrderDto.builder()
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

    private List<MaterialPrepOrderItemDto> toItemDtos(List<MaterialPrepOrderItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream().map(this::toItemDto).toList();
    }

    public MaterialPrepOrderItemDto toItemDto(MaterialPrepOrderItem item) {
        if (item == null) {
            return null;
        }
        return MaterialPrepOrderItemDto.builder()
            .id(item.getId())
            .category(item.getCategory())
            .materialId(item.getMaterial() != null ? item.getMaterial().getId() : null)
            .material(materialConverter.toVo(item.getMaterial() != null ? item.getMaterial().getId() : null).orElse(null))
            .supplierId(item.getSupplier() != null ? item.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(item.getSupplier() != null ? item.getSupplier().getId() : null).orElse(null))
            .quantity(item.getQuantity())
            .remark(item.getRemark())
            .build();
    }

    public Optional<MaterialPrepOrderVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPrepOrderRepository.findById(id).map(this::toVo);
    }

    public MaterialPrepOrderVo toVo(MaterialPrepOrder preparation) {
        if (preparation == null) {
            return null;
        }
        return MaterialPrepOrderVo.builder()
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


