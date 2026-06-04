package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.actions.ImportOrderAction;
import com.motiveschina.erp.application.model.dto.ImportOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialBondedDto;
import com.motiveschina.erp.application.model.dto.MaterialImportDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.shipment.imp.ImportOrder;
import com.motiveschina.erp.domain.shipment.imp.MaterialBonded;
import com.motiveschina.erp.domain.shipment.imp.MaterialImport;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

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
        return modelMapper.map(materialImport, MaterialImportDto.class)
            .setImportOrderId(materialImport.getImportOrder() != null ? materialImport.getImportOrder().getId() : null)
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
        return modelMapper.map(materialBonded, MaterialBondedDto.class)
            .setMaterialImportId(materialBonded.getMaterialImport() != null ? materialBonded.getMaterialImport().getId() : null)
            .setEmlHeadId(materialBonded.getEmlHead() != null ? materialBonded.getEmlHead().getId() : null);
    }

    public List<MaterialBondedDto> toMaterialBondedDtoList(List<MaterialBonded> materialBondeds) {
        if (materialBondeds == null) return null;
        return materialBondeds.stream()
            .map(this::toMaterialBondedDto)
            .collect(Collectors.toList());
    }
}