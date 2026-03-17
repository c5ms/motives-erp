package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseScheduleDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseContractVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderRepository;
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

    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;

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

        return modelMapper.map(purchaseSchedule, MaterialPurchaseScheduleDto.class)
            .setMaterial(Optional.ofNullable(purchaseSchedule.getMaterial()).map(this::toMaterialVo).orElse(null))
            .setSupplier(Optional.ofNullable(purchaseSchedule.getSupplier()).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setCustomer(Optional.ofNullable(purchaseSchedule.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setBulkOrder(Optional.ofNullable(purchaseSchedule.getBulkOrderId())
                .flatMap(bulkOrderRepository::findById)
                .map((element) -> modelMapper.map(element, BulkOrderVo.class))
                .orElse(null))
            .setPurchaseOrder(Optional.ofNullable(purchaseSchedule.getPurchaseOrderId())
                .flatMap(materialPurchaseOrderRepository::findById)
                .map((element) -> modelMapper.map(element, MaterialPurchaseOrderVo.class))
                .orElse(null))
            .setStyleId(purchaseSchedule.getStyle() != null ? purchaseSchedule.getStyle().getId() : null)
            .setStyle(Optional.ofNullable(purchaseSchedule.getStyle()).map(s -> modelMapper.map(s, StyleVo.class)).orElse(null))
            .setContract(Optional.ofNullable(purchaseSchedule.getContract()).map(c -> modelMapper.map(c, MaterialPurchaseContractVo.class)).orElse(null));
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
