package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseDetailDto;
import com.motiveschina.erp.application.model.vo.MaterialRequirementVo;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseDetail;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseDetailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseDetailConverter {

    private final MaterialPurchaseDetailRepository materialPurchaseDetailRepository;

    public Optional<MaterialPurchaseDetailDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseDetailRepository.findById(id).map(this::toDto);
    }

    public MaterialPurchaseDetailDto toDto(MaterialPurchaseDetail detail) {
        if (detail == null) {
            return null;
        }

        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var supplierMaterialConverter = SpringUtil.getBean(SupplierMaterialConverter.class);
        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);
        var materialRequirementConverter = SpringUtil.getBean(MaterialRequirementConverter.class);

        // 从物料需求中取需求/已采/待采数量
        MaterialRequirementVo requirementVo = Optional.ofNullable(detail.getMaterialRequirementId())
            .flatMap(materialRequirementConverter::toVo)
            .orElse(null);

        return MaterialPurchaseDetailDto.builder()
            .id(detail.getId())
            .version(detail.getVersion())
            .materialRequirementId(detail.getMaterialRequirementId())
            .salesOrderId(detail.getSalesOrderId())
            .salesOrderItemId(detail.getSalesOrderItemId())
            .salesOrderItem(salesOrderConverter.toItemVo(detail.getSalesOrderItemId()).orElse(null))
            .salesOrder(salesOrderConverter.toVo(detail.getSalesOrderId()).orElse(null))
            .materialId(detail.getMaterial() != null ? detail.getMaterial().getId() : null)
            .material(materialConverter.toVo(detail.getMaterial() != null ? detail.getMaterial().getId() : null).orElse(null))
            .supplierMaterialId(detail.getSupplierMaterial() != null ? detail.getSupplierMaterial().getId() : null)
            .supplierMaterial(detail.getSupplierMaterial() != null ? supplierMaterialConverter.toVo(detail.getSupplierMaterial()) : null)
            .quantity(detail.getQuantity())
            .price(detail.getPrice())
            .demandQty(requirementVo != null ? requirementVo.getDemandQty() : null)
            .acquiredQty(requirementVo != null ? requirementVo.getAcquiredQty() : null)
            .pendingQty(requirementVo != null ? requirementVo.getPendingQty() : null)
            .materialPurchaseItemId(detail.getMaterialPurchaseItem() != null ? detail.getMaterialPurchaseItem().getId() : null)
            .build();
    }
}

