package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseOrderItemDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrder;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderItem;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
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
public class MaterialPurchaseOrderConverter {

    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final CustomerRepository customerRepository;
    private final MaterialRepository materialRepository;
    private final SupplierRepository supplierRepository;
    private final ModelMapper modelMapper;

    public MaterialPurchaseOrderDto toDto(MaterialPurchaseOrder order) {
        if (order == null) return null;
        var customerId = order.getCustomer() != null ? order.getCustomer().getId() : null;
        return modelMapper.map(order, MaterialPurchaseOrderDto.class)
            .setCustomerId(customerId)
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setItems(toItemDtos(order.getItems()));
    }

    private List<MaterialPurchaseOrderItemDto> toItemDtos(List<MaterialPurchaseOrderItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        return items.stream().map(this::toItemDto).toList();
    }

    public MaterialPurchaseOrderItemDto toItemDto(MaterialPurchaseOrderItem item) {
        if (item == null) return null;
        var materialId = item.getMaterial() != null ? item.getMaterial().getId() : null;
        var supplierId = item.getSupplier() != null ? item.getSupplier().getId() : null;
        return modelMapper.map(item, MaterialPurchaseOrderItemDto.class)
            .setMaterialId(materialId)
            .setMaterial(Optional.ofNullable(materialId).flatMap(materialRepository::findById).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setSupplierId(supplierId)
            .setSupplier(Optional.ofNullable(supplierId).flatMap(supplierRepository::findById).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null));
    }

    public Optional<MaterialPurchaseOrderVo> toVo(Long id) {
        if (id == null) return Optional.empty();
        return materialPurchaseOrderRepository.findById(id).map(this::toVo);
    }

    public MaterialPurchaseOrderVo toVo(MaterialPurchaseOrder order) {
        if (order == null) return null;
        return modelMapper.map(order, MaterialPurchaseOrderVo.class);
    }
}
