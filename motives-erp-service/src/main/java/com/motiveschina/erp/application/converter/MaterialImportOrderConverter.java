package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.actions.MaterialImportOrderAction;
import com.motiveschina.erp.application.model.dto.MaterialImportEntryDto;
import com.motiveschina.erp.application.model.dto.MaterialImportOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialBondedDto;
import com.motiveschina.erp.application.model.dto.MaterialImportDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SasNptsEmlImgVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.shipment.material.MaterialImportEntry;
import com.motiveschina.erp.domain.shipment.material.MaterialImportOrder;
import com.motiveschina.erp.domain.shipment.material.MaterialBonded;
import com.motiveschina.erp.domain.shipment.material.MaterialImport;
import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlImg;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class MaterialImportOrderConverter {

    private final ModelMapper modelMapper;
    private final ActionManager actionManager;

    public MaterialImportOrderDto toDto(MaterialImportOrder materialImportOrder) {
        if (materialImportOrder == null) return null;
        return modelMapper.map(materialImportOrder, MaterialImportOrderDto.class)
            .setNo(materialImportOrder.getNo() != null ? materialImportOrder.getNo().toString() : null)
            .setCompanyId(materialImportOrder.getCompany() != null ? materialImportOrder.getCompany().getId() : null)
            .setCompanyVo(Optional.ofNullable(materialImportOrder.getCompany()).map(c -> modelMapper.map(c, CompanyVo.class)).orElse(null))
            .setSupplierId(materialImportOrder.getSupplier() != null ? materialImportOrder.getSupplier().getId() : null)
            .setSupplierVo(Optional.ofNullable(materialImportOrder.getSupplier()).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setAction(actionManager.getPermission(materialImportOrder, MaterialImportOrderAction.class));
    }

    public List<MaterialImportOrderDto> toDtoList(List<MaterialImportOrder> materialImportOrders) {
        if (materialImportOrders == null) return null;
        return materialImportOrders.stream()
            .map(this::toDto)
            .collect(Collectors.toList());
    }

    public MaterialImportDto toMaterialImportDto(MaterialImport materialImport) {
        if (materialImport == null) return null;
        // 计算已分配保税数量和剩余可分配数量
        BigDecimal assignedQty = BigDecimal.ZERO;
        if (materialImport.getMaterialBondeds() != null) {
            assignedQty = materialImport.getMaterialBondeds().stream()
                .map(MaterialBonded::getBondedQty)
                .filter(q -> q != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        BigDecimal remainingQty = BigDecimal.ZERO;
        if (materialImport.getImportQty() != null) {
            remainingQty = materialImport.getImportQty().subtract(assignedQty);
        }
        return modelMapper.map(materialImport, MaterialImportDto.class)
            .setImportOrderId(materialImport.getMaterialImportOrder() != null ? materialImport.getMaterialImportOrder().getId() : null)
            .setImportOrderNo(materialImport.getMaterialImportOrder() != null ? materialImport.getMaterialImportOrder().getNo().toString() : null)
            .setPurchaseScheduleId(materialImport.getPurchaseSchedule() != null ? materialImport.getPurchaseSchedule().getId() : null)
            .setPurchaseOrderId(materialImport.getPurchaseOrder() != null ? materialImport.getPurchaseOrder().getId() : null)
            .setBulkOrderId(materialImport.getBulkOrder() != null ? materialImport.getBulkOrder().getId() : null)
            .setMaterialId(materialImport.getMaterial() != null ? materialImport.getMaterial().getId() : null)
            .setMaterialVo(Optional.ofNullable(materialImport.getMaterial()).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setSupplierId(materialImport.getSupplier() != null ? materialImport.getSupplier().getId() : null)
            .setSupplierVo(Optional.ofNullable(materialImport.getSupplier()).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setReceiveFactoryId(materialImport.getReceiveFactory() != null ? materialImport.getReceiveFactory().getId() : null)
            .setReceiveFactoryVo(Optional.ofNullable(materialImport.getReceiveFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setCompanyId(materialImport.getCompany() != null ? materialImport.getCompany().getId() : null)
            .setCompanyVo(Optional.ofNullable(materialImport.getCompany()).map(c -> modelMapper.map(c, CompanyVo.class)).orElse(null))
            .setCustomerId(materialImport.getCustomer() != null ? materialImport.getCustomer().getId() : null)
            .setCustomerVo(Optional.ofNullable(materialImport.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setStyleId(materialImport.getStyle() != null ? materialImport.getStyle().getId() : null)
            .setAssignedQty(assignedQty)
            .setRemainingQty(remainingQty)
            .setMaterialBondeds(toMaterialBondedDtoList(materialImport.getMaterialBondeds()));
    }

    public List<MaterialImportDto> toMaterialImportDtoList(List<MaterialImport> materialImports) {
        if (materialImports == null) return null;
        return materialImports.stream()
            .map(this::toMaterialImportDto)
            .collect(Collectors.toList());
    }

    public MaterialBondedDto toMaterialBondedDto(MaterialBonded materialBonded) {
        if (materialBonded == null) return null;
        var dto = modelMapper.map(materialBonded, MaterialBondedDto.class)
            .setMaterialImportId(materialBonded.getMaterialImport() != null ? materialBonded.getMaterialImport().getId() : null)
            .setEmlHeadId(materialBonded.getEmlHead() != null ? materialBonded.getEmlHead().getId() : null);
        if (materialBonded.getEmlHead() != null) {
            dto.setEmlNo(materialBonded.getEmlHead().getEmlNo());
            if (materialBonded.getEmlImgNo() != null && materialBonded.getEmlHead().getSasNptsEmlImgs() != null) {
                for (SasNptsEmlImg img : materialBonded.getEmlHead().getSasNptsEmlImgs()) {
                    if (materialBonded.getEmlImgNo().equals(img.getGdsSeqNo())) {
                        dto.setGdsNm(img.getGdsNm());
                        dto.setGdeCd(img.getGdeCd());
                        dto.setDclQty(img.getDclQty());
                        dto.setImpQty(img.getImpQty());
                        dto.setExpConsumeQty(img.getExpConsumeQty());
                        dto.setTheorRemainImpQty(img.getTheorRemainImpQty());
                        break;
                    }
                }
            }
        }
        return dto;
    }

    public List<MaterialBondedDto> toMaterialBondedDtoList(List<MaterialBonded> materialBondeds) {
        if (materialBondeds == null) return null;
        return materialBondeds.stream()
            .map(this::toMaterialBondedDto)
            .collect(Collectors.toList());
    }

    public MaterialImportEntryDto toMaterialImportEntryDto(MaterialImportEntry materialMaterialImportEntry) {
        if (materialMaterialImportEntry == null) return null;
        var dto = modelMapper.map(materialMaterialImportEntry, MaterialImportEntryDto.class)
            .setEmlImgId(materialMaterialImportEntry.getEmlImg() != null ? materialMaterialImportEntry.getEmlImg().getId() : null)
            .setCurrency(materialMaterialImportEntry.getCurrency())
            .setUnitPrice(materialMaterialImportEntry.getUnitPrice())
            .setTotalAmount(materialMaterialImportEntry.getTotalAmount());
        if (materialMaterialImportEntry.getEmlImg() != null) {
            SasNptsEmlImg emlImg = materialMaterialImportEntry.getEmlImg();
            dto.setEmlImgVo(modelMapper.map(emlImg, SasNptsEmlImgVo.class));
            if (emlImg.getSasNptsEmlHead() != null) {
                dto.setEmlNo(emlImg.getSasNptsEmlHead().getEmlNo());
            }
            // 计算申报总价（用于海关申报参考）
            if (materialMaterialImportEntry.getBondedQty() != null && emlImg.getDclUprcAmt() != null) {
                dto.setDclTotalAmt(materialMaterialImportEntry.getBondedQty().multiply(emlImg.getDclUprcAmt()));
            }
        }
        return dto;
    }

    public List<MaterialImportEntryDto> toMaterialImportEntryDtoList(List<MaterialImportEntry> materialImportEntries) {
        if (materialImportEntries == null) return null;
        return materialImportEntries.stream()
            .map(this::toMaterialImportEntryDto)
            .collect(Collectors.toList());
    }
}
