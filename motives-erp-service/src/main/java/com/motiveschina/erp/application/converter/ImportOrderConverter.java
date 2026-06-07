package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.actions.ImportOrderAction;
import com.motiveschina.erp.application.model.dto.ImportEntryDto;
import com.motiveschina.erp.application.model.dto.ImportOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialBondedDto;
import com.motiveschina.erp.application.model.dto.MaterialImportDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SasNptsEmlImgVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.shipment.imp.ImportEntry;
import com.motiveschina.erp.domain.shipment.imp.ImportOrder;
import com.motiveschina.erp.domain.shipment.imp.MaterialBonded;
import com.motiveschina.erp.domain.shipment.imp.MaterialImport;
import com.motiveschina.erp.domain.shipment.singwindow.SasNptsEmlImg;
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
public class ImportOrderConverter {

    private final ModelMapper modelMapper;
    private final ActionManager actionManager;

    public ImportOrderDto toDto(ImportOrder importOrder) {
        if (importOrder == null) return null;
        return modelMapper.map(importOrder, ImportOrderDto.class)
            .setNo(importOrder.getNo() != null ? importOrder.getNo().toString() : null)
            .setCompanyId(importOrder.getCompany() != null ? importOrder.getCompany().getId() : null)
            .setCompanyVo(Optional.ofNullable(importOrder.getCompany()).map(c -> modelMapper.map(c, CompanyVo.class)).orElse(null))
            .setSupplierId(importOrder.getSupplier() != null ? importOrder.getSupplier().getId() : null)
            .setSupplierVo(Optional.ofNullable(importOrder.getSupplier()).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setAction(actionManager.getPermission(importOrder, ImportOrderAction.class));
    }

    public List<ImportOrderDto> toDtoList(List<ImportOrder> importOrders) {
        if (importOrders == null) return null;
        return importOrders.stream()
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
            .setImportOrderId(materialImport.getImportOrder() != null ? materialImport.getImportOrder().getId() : null)
            .setImportOrderNo(materialImport.getImportOrder() != null ? materialImport.getImportOrder().getNo().toString() : null)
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

    public ImportEntryDto toImportEntryDto(ImportEntry importEntry) {
        if (importEntry == null) return null;
        var dto = modelMapper.map(importEntry, ImportEntryDto.class)
            .setEmlImgId(importEntry.getEmlImg() != null ? importEntry.getEmlImg().getId() : null)
            .setCurrency(importEntry.getCurrency())
            .setUnitPrice(importEntry.getUnitPrice())
            .setTotalAmount(importEntry.getTotalAmount());
        if (importEntry.getEmlImg() != null) {
            SasNptsEmlImg emlImg = importEntry.getEmlImg();
            dto.setEmlImgVo(modelMapper.map(emlImg, SasNptsEmlImgVo.class));
            if (emlImg.getSasNptsEmlHead() != null) {
                dto.setEmlNo(emlImg.getSasNptsEmlHead().getEmlNo());
            }
            // 计算申报总价（用于海关申报参考）
            if (importEntry.getBondedQty() != null && emlImg.getDclUprcAmt() != null) {
                dto.setDclTotalAmt(importEntry.getBondedQty().multiply(emlImg.getDclUprcAmt()));
            }
        }
        return dto;
    }

    public List<ImportEntryDto> toImportEntryDtoList(List<ImportEntry> importEntries) {
        if (importEntries == null) return null;
        return importEntries.stream()
            .map(this::toImportEntryDto)
            .collect(Collectors.toList());
    }
}