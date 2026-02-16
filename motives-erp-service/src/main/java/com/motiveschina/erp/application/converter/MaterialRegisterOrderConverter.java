package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialRegisterOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialRegisterOrderItemDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.material.manage.MaterialRegisterOrder;
import com.motiveschina.erp.domain.material.manage.MaterialRegisterOrderItem;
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
public class MaterialRegisterOrderConverter {

    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;
    private final ModelMapper modelMapper;

    public MaterialRegisterOrderDto toDto(MaterialRegisterOrder order) {
        if (order == null) return null;
        var items = order.getItems() == null ? Collections.<MaterialRegisterOrderItemDto>emptyList() : order.getItems().stream().map(this::toItemDto).toList();
        return buildDto(order, items);
    }

    public MaterialRegisterOrderDto toSimpleDto(MaterialRegisterOrder order) {
        if (order == null) return null;
        return buildDto(order, Collections.emptyList());
    }

    private MaterialRegisterOrderDto buildDto(MaterialRegisterOrder order, List<MaterialRegisterOrderItemDto> items) {
        var supplierId = order.getSupplier() != null ? order.getSupplier().getId() : null;
        var customerId = order.getCustomer() != null ? order.getCustomer().getId() : null;
        return new MaterialRegisterOrderDto()
            .setId(order.getId())
            .setVersion(order.getVersion())
            .setNo(order.getNo())
            .setStatus(order.getStatus())
            .setCategory(order.getCategory())
            .setType(order.getType())
            .setPath(order.getPath())
            .setNature(order.getNature())
            .setSupplierArticle(order.getSupplierArticle())
            .setCustomerArticle(order.getCustomerArticle())
            .setSource(order.getSource())
            .setPurchaseUnit(order.getPurchaseUnit())
            .setPurchaseCurrency(order.getPurchaseCurrency())
            .setBaseUnit(order.getBaseUnit())
            .setInvoiceName(order.getInvoiceName())
            .setTechnique(order.getTechnique())
            .setConstruction(order.getConstruction())
            .setDensity(order.getDensity())
            .setComposition(order.getComposition())
            .setCompositionEn(order.getCompositionEn())
            .setInvoiceNameEn(order.getInvoiceNameEn())
            .setWeight(order.getWeight())
            .setConversionRate(order.getConversionRate())
            .setMinimumOrderQuantity(order.getMinimumOrderQuantity())
            .setProductionCycleDays(order.getProductionCycleDays())
            .setRemark(order.getRemark())
            .setItems(items)
            .setSupplierId(supplierId)
            .setSupplier(Optional.ofNullable(supplierId).flatMap(supplierRepository::findById).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setCustomerId(customerId)
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null));
    }

    public MaterialRegisterOrderItemDto toItemDto(MaterialRegisterOrderItem item) {
        if (item == null) {
            return null;
        }
        return new MaterialRegisterOrderItemDto()
            .setId(item.getId())
            .setSpecification(item.getSpecification())
            .setColor(item.getColor())
            .setColorEn(item.getColorEn())
            .setPrice(item.getPrice())
            .setSpecialPrice(item.getSpecialPrice())
            .setExclusivePrice(item.getExclusivePrice())
            .setInternalArticle(item.getInternalArticle())
            .setMaterialId(item.getMaterialId());
    }
}
