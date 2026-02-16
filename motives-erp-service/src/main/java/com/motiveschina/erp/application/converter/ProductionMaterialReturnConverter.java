package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ProductionMaterialReturnDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReturnItemDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturnItem;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturnRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductionMaterialReturnConverter {

    private final ProductionMaterialReturnRepository productionMaterialReturnRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final CustomerRepository customerRepository;
    private final FactoryRepository factoryRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final MaterialRepository materialRepository;
    private final ModelMapper modelMapper;

    public ProductionMaterialReturnDto toDto(ProductionMaterialReturn returnDoc) {
        if (returnDoc == null) return null;
        var factoryId = returnDoc.getFactory() != null ? returnDoc.getFactory().getId() : null;
        var customerId = returnDoc.getCustomer() != null ? returnDoc.getCustomer().getId() : null;
        return new ProductionMaterialReturnDto()
            .setId(returnDoc.getId())
            .setNo(returnDoc.getNo() != null ? returnDoc.getNo().toString() : null)
            .setFactoryId(factoryId)
            .setFactory(Optional.ofNullable(factoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setCustomerId(customerId)
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setBulkOrderId(returnDoc.getBulkOrderId())
            .setBulkOrder(Optional.ofNullable(returnDoc.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setProductionScheduleId(returnDoc.getProductionScheduleId())
            .setProductionSchedule(Optional.ofNullable(returnDoc.getProductionScheduleId()).flatMap(productionScheduleRepository::findById).map(s -> modelMapper.map(s, ProductionScheduleVo.class)).orElse(null))
            .setStatus(returnDoc.getStatus())
            .setItems(toItemDtos(returnDoc.getItems()));
    }

    private List<ProductionMaterialReturnItemDto> toItemDtos(List<ProductionMaterialReturnItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        return items.stream().map(this::toItemDto).toList();
    }

    private ProductionMaterialReturnItemDto toItemDto(ProductionMaterialReturnItem item) {
        var materialId = item.getMaterial() != null ? item.getMaterial().getId() : null;
        return new ProductionMaterialReturnItemDto()
            .setId(item.getId())
            .setInventoryId(item.getInventoryId())
            .setMaterialId(materialId)
            .setMaterial(Optional.ofNullable(materialId).flatMap(materialRepository::findById).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setReceivedQty(item.getReceivedQty())
            .setExpectedConsumeQty(item.getExpectedConsumeQty())
            .setExpectedRemainQty(item.getExpectedRemainQty())
            .setActualRemainQty(item.getActualRemainQty())
            .setActualConsumeQty(item.getActualConsumeQty())
            .setBusinessRemark(item.getBusinessRemark())
            .setFactoryRemark(item.getFactoryRemark());
    }
}
