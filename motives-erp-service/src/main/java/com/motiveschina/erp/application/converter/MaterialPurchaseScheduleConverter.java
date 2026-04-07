package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseScheduleDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseContractVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.sys.material.Material;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialPurchaseScheduleConverter {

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
        var contractVo = Optional.ofNullable(contract).map(c -> BeanUtil.copyProperties(c, MaterialPurchaseContractVo.class)).orElse(null);
        if (contractVo != null) {
            contractVo.setCompanyId(contract.getCompany() != null ? contract.getCompany().getId() : null);
        }

        var dto = BeanUtil.copyProperties(purchaseSchedule, MaterialPurchaseScheduleDto.class);
        dto.setRequestId(purchaseSchedule.getRequest() != null ? purchaseSchedule.getRequest().getId() : null);
        dto.setSupplierId(purchaseSchedule.getSupplier() != null ? purchaseSchedule.getSupplier().getId() : null);
        dto.setMaterialId(purchaseSchedule.getMaterial() != null ? purchaseSchedule.getMaterial().getId() : null);
        dto.setMaterial(Optional.ofNullable(purchaseSchedule.getMaterial()).map(this::toMaterialVo).orElse(null));
        dto.setSupplier(Optional.ofNullable(purchaseSchedule.getSupplier()).map(s -> BeanUtil.copyProperties(s, SupplierVo.class)).orElse(null));
        dto.setCustomer(Optional.ofNullable(purchaseSchedule.getCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setBulkOrderId(purchaseSchedule.getBulkOrder() != null ? purchaseSchedule.getBulkOrder().getId() : null);
        dto.setBulkOrder(Optional.ofNullable(purchaseSchedule.getBulkOrder()).map(o -> BeanUtil.copyProperties(o, BulkOrderVo.class)).orElse(null));
        dto.setPurchaseOrder(Optional.ofNullable(purchaseSchedule.getPurchaseOrder()).map(o -> BeanUtil.copyProperties(o, MaterialPurchaseOrderVo.class)).orElse(null));
        dto.setStyleId(purchaseSchedule.getStyle() != null ? purchaseSchedule.getStyle().getId() : null);
        dto.setStyle(Optional.ofNullable(purchaseSchedule.getStyle()).map(s -> BeanUtil.copyProperties(s, StyleVo.class)).orElse(null));
        dto.setContract(contractVo);
        return dto;
    }

    private MaterialVo toMaterialVo(Material m) {
        if (m == null) return null;
        MaterialVo vo = BeanUtil.copyProperties(m, MaterialVo.class);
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
