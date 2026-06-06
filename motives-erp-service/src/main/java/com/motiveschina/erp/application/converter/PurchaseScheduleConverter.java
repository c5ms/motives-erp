package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.converter.MaterialPriceConverter;
import com.motiveschina.erp.application.model.dto.AvailableScheduleDto;
import com.motiveschina.erp.application.model.dto.PurchaseScheduleDto;
import com.motiveschina.erp.application.model.dto.PurchasePositionDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseSchedule;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleRepository;
import com.motiveschina.erp.domain.sys.material.Material;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PurchaseScheduleConverter {

    private final ModelMapper modelMapper;
    private final PurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final MaterialPriceConverter materialPriceConverter;

    public Optional<PurchaseScheduleDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseScheduleRepository.findById(id).map(this::toDto);
    }

    public PurchaseScheduleDto toDto(PurchaseSchedule purchaseSchedule) {
        if (purchaseSchedule == null) {
            return null;
        }

        var contract = purchaseSchedule.getPurchaseOrder();
        var contractVo = Optional.ofNullable(contract).map(c -> modelMapper.map(c, PurchaseOrderVo.class)).orElse(null);
        if (contractVo != null) {
            contractVo.setCompanyId(contract.getCompany() != null ? contract.getCompany().getId() : null);
            contractVo.setCompanyName(contract.getCompany() != null ? contract.getCompany().getName() : null);
        }

        return modelMapper.map(purchaseSchedule, PurchaseScheduleDto.class)
            .setMaterial(Optional.ofNullable(purchaseSchedule.getMaterial()).map(this::toMaterialVo).orElse(null))
            .setMaterialPriceId(purchaseSchedule.getMaterialPrice() != null ? purchaseSchedule.getMaterialPrice().getId() : null)
            .setMaterialPrice(Optional.ofNullable(purchaseSchedule.getMaterialPrice()).map(materialPriceConverter::toVo).orElse(null))
            .setSupplier(Optional.ofNullable(purchaseSchedule.getSupplier()).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setCustomer(Optional.ofNullable(purchaseSchedule.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setBulkOrderId(purchaseSchedule.getBulkOrder() != null ? purchaseSchedule.getBulkOrder().getId() : null)
            .setBulkOrder(Optional.ofNullable(purchaseSchedule.getBulkOrder()).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setPurchaseRequest(Optional.ofNullable(purchaseSchedule.getPurchaseRequest()).map(o -> modelMapper.map(o, PurchaseRequestVo.class)).orElse(null))
            .setStyleId(purchaseSchedule.getStyle() != null ? purchaseSchedule.getStyle().getId() : null)
            .setStyle(Optional.ofNullable(purchaseSchedule.getStyle()).map(s -> modelMapper.map(s, StyleVo.class)).orElse(null))
            .setFactory(Optional.ofNullable(purchaseSchedule.getRequest())
                .map(r -> r.getFactory())
                .map(f -> modelMapper.map(f, FactoryVo.class))
                .orElse(null))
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

    public AvailableScheduleDto toAvailableScheduleDto(PurchaseSchedule schedule) {
        var dto = new AvailableScheduleDto();
        dto.setScheduleId(schedule.getId());
        dto.setContractId(schedule.getPurchaseOrder() != null ? schedule.getPurchaseOrder().getId() : null);
        dto.setContractNo(schedule.getPurchaseOrder() != null && schedule.getPurchaseOrder().getNo() != null
            ? schedule.getPurchaseOrder().getNo().toString() : null);
        dto.setMaterialId(schedule.getMaterial() != null ? schedule.getMaterial().getId() : null);
        dto.setMaterialCode(schedule.getMaterial() != null ? schedule.getMaterial().getCode() : null);
        dto.setMaterialName(schedule.getMaterial() != null ? schedule.getMaterial().getInvoiceName() : null);
        dto.setSupplierId(schedule.getSupplier() != null ? schedule.getSupplier().getId() : null);
        dto.setSupplierShortName(schedule.getSupplier() != null ? schedule.getSupplier().getShortName() : null);
        dto.setStyleId(schedule.getStyle() != null ? schedule.getStyle().getId() : null);
        dto.setStyleName(schedule.getStyle() != null ? schedule.getStyle().getStyleName() : null);
        dto.setBulkOrderId(schedule.getBulkOrder() != null ? schedule.getBulkOrder().getId() : null);
        dto.setBulkOrderNo(schedule.getBulkOrder() != null && schedule.getBulkOrder().getNo() != null
            ? schedule.getBulkOrder().getNo().toString() : null);
        var request = schedule.getRequest();
        dto.setFactoryId(request != null && request.getFactory() != null ? request.getFactory().getId() : null);
        dto.setFactoryName(request != null && request.getFactory() != null ? request.getFactory().getName() : null);
        dto.setPurchaseQuantity(schedule.getPurchaseQuantity());
        dto.setCurrency(schedule.getCurrency());
        dto.setContractUnitPrice(schedule.getUnitPrice());
        dto.setPurchaseOrderEntryId(schedule.getPurchaseOrderEntry() != null ? schedule.getPurchaseOrderEntry().getId() : null);
        return dto;
    }

}
