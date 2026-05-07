package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleMaterialRequestDto;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.develop.bom.SampleBomRepository;
import com.motiveschina.erp.domain.develop.material.SampleMaterialRequest;
import com.motiveschina.erp.domain.develop.order.SampleOrderRepository;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.framework.core.DomainRoot;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 样料申请单转换器
 */
@Component
@RequiredArgsConstructor
public class SampleMaterialRequestConverter {

    private final ModelMapper modelMapper;
    private final SampleOrderRepository sampleOrderRepository;
    private final SampleBomRepository sampleBomRepository;

    public SampleMaterialRequestDto toDto(SampleMaterialRequest entity) {
        if (entity == null) return null;

        var dto = new SampleMaterialRequestDto();
        BeanUtil.copyProperties(entity, dto);

        dto.setNo(Optional.ofNullable(entity.getNo())
            .map(n -> n.toString())
            .orElse(null));

        dto.setMaterial(Optional.ofNullable(entity.getMaterial())
            .map(m -> modelMapper.map(m, MaterialVo.class))
            .orElse(null));

        dto.setMaterialId(Optional.ofNullable(entity.getMaterial())
            .map(DomainRoot::getId)
            .orElse(null));

        Optional.ofNullable(entity.getMaterial())
            .map(Material::getSupplier)
            .ifPresent(supplier -> {
                dto.setSupplierId(supplier.getId());
                dto.setSupplierName(supplier.getShortName() != null ? supplier.getShortName() : supplier.getName());
            });

        dto.setSampleOrderNo(Optional.ofNullable(entity.getSampleOrderId())
            .flatMap(sampleOrderRepository::findById)
            .map(order -> order.getNo() != null ? order.getNo().toString() : null)
            .orElse(null));

        Optional.ofNullable(entity.getSampleBomId())
            .flatMap(sampleBomRepository::findById)
            .ifPresent(bom -> {
                dto.setPurchaseConsumption(bom.getPurchaseConsumption());
            });

        Optional.ofNullable(entity.getMaterial())
            .ifPresent(material -> {
                dto.setUnitPrice(material.getPrice());
                dto.setCurrency(material.getPurchaseCurrency());
            });

        if (dto.getPurchaseQty() != null && dto.getDemandQty() != null) {
            dto.setPurchaseDiff(dto.getPurchaseQty().subtract(dto.getDemandQty()));
            dto.setIsOverPurchase(dto.getPurchaseDiff().compareTo(java.math.BigDecimal.ZERO) > 0);
        }

        return dto;
    }
}