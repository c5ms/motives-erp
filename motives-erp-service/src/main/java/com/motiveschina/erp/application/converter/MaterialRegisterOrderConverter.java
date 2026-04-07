package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.MaterialRegisterOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialRegisterOrderItemDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.material.manage.MaterialRegisterOrder;
import com.motiveschina.erp.domain.material.manage.MaterialRegisterOrderItem;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class MaterialRegisterOrderConverter {

    public MaterialRegisterOrderDto toDto(MaterialRegisterOrder order) {
        if (order == null) return null;
        var dto = new MaterialRegisterOrderDto()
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
            .setIsCustomerSpecified(order.getIsCustomerSpecified())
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
            .setItems(order.getItems().stream().map(this::toItemDto).toList())
            .setSupplierId(order.getSupplier() != null ? order.getSupplier().getId() : null)
            .setSupplier(Optional.ofNullable(order.getSupplier()).map(s -> BeanUtil.copyProperties(s, SupplierVo.class)).orElse(null))
            .setCustomerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
            .setCustomer(Optional.ofNullable(order.getCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        return dto;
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
