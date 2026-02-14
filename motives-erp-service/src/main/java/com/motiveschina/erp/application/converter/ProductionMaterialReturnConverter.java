package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReturnDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReturnItemDto;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturnItem;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturnRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductionMaterialReturnConverter {

    private final ProductionMaterialReturnRepository productionMaterialReturnRepository;

    public Optional<ProductionMaterialReturnDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return productionMaterialReturnRepository.findById(id).map(this::toDto);
    }

    public ProductionMaterialReturnDto toDto(ProductionMaterialReturn returnDoc) {
        if (returnDoc == null) {
            return null;
        }
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        var productionScheduleConverter = SpringUtil.getBean(ProductionScheduleConverter.class);
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        return ProductionMaterialReturnDto.builder()
            .id(returnDoc.getId())
            .no(returnDoc.getNo() != null ? returnDoc.getNo().toString() : null)
            .factoryId(returnDoc.getFactory() != null ? returnDoc.getFactory().getId() : null)
            .factory(factoryConverter.toVo(returnDoc.getFactory() != null ? returnDoc.getFactory().getId() : null).orElse(null))
            .customerId(returnDoc.getCustomer() != null ? returnDoc.getCustomer().getId() : null)
            .customer(customerConverter.toVo(returnDoc.getCustomer() != null ? returnDoc.getCustomer().getId() : null).orElse(null))
            .bulkOrderId(returnDoc.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(returnDoc.getBulkOrderId()).orElse(null))
            .productionScheduleId(returnDoc.getProductionScheduleId())
            .productionSchedule(productionScheduleConverter.toVo(returnDoc.getProductionScheduleId()).orElse(null))
            .status(returnDoc.getStatus())
            .items(toItemDtos(returnDoc.getItems(), materialConverter))
            .build();
    }

    private List<ProductionMaterialReturnItemDto> toItemDtos(List<ProductionMaterialReturnItem> items, MaterialConverter materialConverter) {
        if (items == null || items.isEmpty()) {
            return new ArrayList<>();
        }
        return items.stream().map(item -> toItemDto(item, materialConverter)).toList();
    }

    private ProductionMaterialReturnItemDto toItemDto(ProductionMaterialReturnItem item, MaterialConverter materialConverter) {
        return ProductionMaterialReturnItemDto.builder()
            .id(item.getId())
            .inventoryId(item.getInventoryId())
            .materialId(item.getMaterial() != null ? item.getMaterial().getId() : null)
            .material(materialConverter.toVo(item.getMaterial() != null ? item.getMaterial().getId() : null).orElse(null))
            .receivedQty(item.getReceivedQty())
            .expectedConsumeQty(item.getExpectedConsumeQty())
            .expectedRemainQty(item.getExpectedRemainQty())
            .actualRemainQty(item.getActualRemainQty())
            .actualConsumeQty(item.getActualConsumeQty())
            .businessRemark(item.getBusinessRemark())
            .factoryRemark(item.getFactoryRemark())
            .build();
    }
}
