package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.actions.MaterialPurchaseContractAction;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractEntry;
import com.motiveschina.erp.domain.shared.model.ContractAmount;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialPurchaseContractConverter {

    private final ActionManager actionManager;

    public MaterialPurchaseContractDto toQueryResult(MaterialPurchaseContract contract) {
        if (contract == null) return null;

        var dto = new MaterialPurchaseContractDto();
        BeanUtil.copyProperties(contract, dto,
            MaterialPurchaseContract.Fields.entries);
        BeanUtil.copyProperties(contract.getAmount(), dto);
        dto.setCompanyId(Optional.ofNullable(contract.getCompany()).map(DomainRoot::getId).orElse(null));
        dto.setSupplierId(Optional.ofNullable(contract.getSupplier()).map(DomainRoot::getId).orElse(null));
        dto.setClauseId(Optional.ofNullable(contract.getClause()).map(DomainRoot::getId).orElse(null));
        dto.setContractFileId(Optional.ofNullable(contract.getContractFile()).map(DomainRoot::getId).orElse(null));
        dto.setAction(actionManager.getPermission(contract, MaterialPurchaseContractAction.class));
        return dto;
    }

    public MaterialPurchaseContractDto toDto(MaterialPurchaseContract contract) {
        if (contract == null) return null;

        var dto = new MaterialPurchaseContractDto();
        BeanUtil.copyProperties(contract, dto,
            MaterialPurchaseContract.Fields.entries);
        BeanUtil.copyProperties(contract.getAmount(), dto);
        dto.setCompanyId(Optional.ofNullable(contract.getCompany()).map(DomainRoot::getId).orElse(null));
        dto.setSupplierId(Optional.ofNullable(contract.getSupplier()).map(DomainRoot::getId).orElse(null));
        dto.setClauseId(Optional.ofNullable(contract.getClause()).map(DomainRoot::getId).orElse(null));
        dto.setContractFileId(Optional.ofNullable(contract.getContractFile()).map(DomainRoot::getId).orElse(null));
        dto.setAction(actionManager.getPermission(contract, MaterialPurchaseContractAction.class));
        dto.setEntries(CollectionUtil.emptyIfNull(contract.getEntries()).stream().map(this::toEntryDto).toList());
        return dto;
    }

    public MaterialPurchaseContractEntryDto toEntryDto(MaterialPurchaseContractEntry entry) {
        var dto = BeanUtil.copyProperties(entry, MaterialPurchaseContractEntryDto.class);

        dto.setStyleId(entry.getStyle() != null ? entry.getStyle().getId() : null);
        dto.setStyle(Optional.ofNullable(entry.getStyle()).map(s -> BeanUtil.copyProperties(s, StyleVo.class)).orElse(null));
        dto.setPurchaseContractId(Optional.ofNullable(entry.getContract()).map(DomainRoot::getId).orElse(null));
        dto.setTotalAmountWithTax(Optional.ofNullable(entry.getContractAmount()).map(ContractAmount::getTotalAmountWithTax).orElse(null));
        dto.setTotalAmount(Optional.ofNullable(entry.getContractAmount()).map(ContractAmount::getTotalAmount).orElse(null));
        dto.setTaxAmount(Optional.ofNullable(entry.getContractAmount()).map(ContractAmount::getTaxAmount).orElse(null));
        return dto;
    }

}
