package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialSampleOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialSampleOrderItemDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.material.sample.MaterialSampleOrder;
import com.motiveschina.erp.domain.material.sample.MaterialSampleOrderItem;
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
public class MaterialSampleOrderConverter {

    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;
    private final ModelMapper modelMapper;

    public MaterialSampleOrderDto toDto(MaterialSampleOrder order) {
        if (order == null) return null;
        var customerId = order.getCustomer() != null ? order.getCustomer().getId() : null;
        return modelMapper.map(order, MaterialSampleOrderDto.class)
            .setCustomerId(customerId)
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setItems(toItemDtos(order.getItems()));
    }

    public MaterialSampleOrderDto toSimpleDto(MaterialSampleOrder order) {
        if (order == null) return null;
        var customerId = order.getCustomer() != null ? order.getCustomer().getId() : null;
        return modelMapper.map(order, MaterialSampleOrderDto.class)
            .setCustomerId(customerId)
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null));
    }

    private List<MaterialSampleOrderItemDto> toItemDtos(List<MaterialSampleOrderItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        return items.stream().map(this::toItemDto).toList();
    }

    public MaterialSampleOrderItemDto toItemDto(MaterialSampleOrderItem item) {
        if (item == null) return null;
        var supplierId = item.getSupplier() != null ? item.getSupplier().getId() : null;
        return modelMapper.map(item, MaterialSampleOrderItemDto.class)
            .setSupplierId(supplierId)
            .setSupplier(Optional.ofNullable(supplierId).flatMap(supplierRepository::findById).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null));
    }
}
