package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseScheduleDto;
import com.motiveschina.erp.application.model.dto.PurchasePositionDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.sys.material.Material;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialPurchaseScheduleConverter {

    private final ModelMapper modelMapper;

    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;

    public Optional<MaterialPurchaseScheduleDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseScheduleRepository.findById(id).map(this::toDto);
    }

    public MaterialPurchaseScheduleDto toDto(MaterialPurchaseSchedule purchaseSchedule) {
        if (purchaseSchedule == null) {
            return null;
        }

        var contract = purchaseSchedule.getContract();
        var contractVo = Optional.ofNullable(contract).map(c -> modelMapper.map(c, MaterialPurchaseContractVo.class)).orElse(null);
        if (contractVo != null) {
            contractVo.setCompanyId(contract.getCompany() != null ? contract.getCompany().getId() : null);
            contractVo.setCompany(Optional.ofNullable(contract.getCompany()).map(c -> modelMapper.map(c, com.motiveschina.erp.application.model.vo.CompanyVo.class)).orElse(null));
        }

        return modelMapper.map(purchaseSchedule, MaterialPurchaseScheduleDto.class)
            .setMaterial(Optional.ofNullable(purchaseSchedule.getMaterial()).map(this::toMaterialVo).orElse(null))
            .setSupplier(Optional.ofNullable(purchaseSchedule.getSupplier()).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setCustomer(Optional.ofNullable(purchaseSchedule.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setBulkOrderId(purchaseSchedule.getBulkOrder() != null ? purchaseSchedule.getBulkOrder().getId() : null)
            .setBulkOrder(Optional.ofNullable(purchaseSchedule.getBulkOrder()).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setPurchaseOrder(Optional.ofNullable(purchaseSchedule.getPurchaseOrder()).map(o -> modelMapper.map(o, MaterialPurchaseOrderVo.class)).orElse(null))
            .setStyleId(purchaseSchedule.getStyle() != null ? purchaseSchedule.getStyle().getId() : null)
            .setStyle(Optional.ofNullable(purchaseSchedule.getStyle()).map(s -> modelMapper.map(s, StyleVo.class)).orElse(null))
            .setContract(contractVo)
            .setPurchasePositionId(purchaseSchedule.getPurchasePosition() != null ? purchaseSchedule.getPurchasePosition().getId() : null)
            .setPurchasePosition(Optional.ofNullable(purchaseSchedule.getPurchasePosition())
                .map(r -> modelMapper.map(r, PurchasePositionDto.class))
                .orElse(null));
    }

    /** 转为 MaterialVo 并显式设置展示用字段，避免懒加载或 ModelMapper 导致前端物料列为空 */
    private MaterialVo toMaterialVo(Material m) {
        if (m == null) return null;
        MaterialVo vo = modelMapper.map(m, MaterialVo.class);
        if (vo != null) {
            if (vo.getCode() == null) vo.setCode(m.getCode());
            if (vo.getSupplierArticle() == null) vo.setSupplierArticle(m.getSupplierArticle());
            if (vo.getInternalArticle() == null) vo.setInternalArticle(m.getInternalArticle());
            if (vo.getInvoiceName() == null) vo.setInvoiceName(m.getInvoiceName());
            if (vo.getPurchaseUnit() == null) vo.setPurchaseUnit(m.getPurchaseUnit());
        }
        return vo;
    }

}
