package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.actions.PurchaseOrderAction;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderEntry;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.core.model.ContractAmount;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PurchaseOrderConverter {

    private final ModelMapper modelMapper;
    private final ActionManager actionManager;

    // toQueryResult 通常用于列表查询，避免返回对象中包含多余字段
    public PurchaseOrderDto toQueryResult(PurchaseOrder contract) {
        if (contract == null) return null;

        var dto = new PurchaseOrderDto();
        BeanUtil.copyProperties(contract, dto,
            PurchaseOrder.Fields.entries);
        BeanUtil.copyProperties(contract.getAmount(), dto);
        dto.setCompanyId(Optional.ofNullable(contract.getCompany()).map(DomainRoot::getId).orElse(null));
        dto.setSupplierId(Optional.ofNullable(contract.getSupplier()).map(DomainRoot::getId).orElse(null));
        dto.setClauseId(Optional.ofNullable(contract.getClause()).map(DomainRoot::getId).orElse(null));
        dto.setContractFileId(Optional.ofNullable(contract.getContractFile()).map(DomainRoot::getId).orElse(null));
        dto.setAction(actionManager.getPermission(contract, PurchaseOrderAction.class));
        return dto;
    }

    // toDto 通常是用单个数据查询，返回对象中包含所有字段
    public PurchaseOrderDto toDto(PurchaseOrder contract) {
        if (contract == null) return null;

        var dto = new PurchaseOrderDto();
        BeanUtil.copyProperties(contract, dto);
        BeanUtil.copyProperties(contract.getAmount(), dto);
        dto.setCompanyId(Optional.ofNullable(contract.getCompany()).map(DomainRoot::getId).orElse(null));
        dto.setCompany(Optional.ofNullable(contract.getCompany()).map(c -> modelMapper.map(c, CompanyVo.class)).orElse(null));
        dto.setSupplierId(Optional.ofNullable(contract.getSupplier()).map(DomainRoot::getId).orElse(null));
        dto.setClauseId(Optional.ofNullable(contract.getClause()).map(DomainRoot::getId).orElse(null));
        dto.setContractFileId(Optional.ofNullable(contract.getContractFile()).map(DomainRoot::getId).orElse(null));
        dto.setAction(actionManager.getPermission(contract, PurchaseOrderAction.class));
        dto.setEntries(CollectionUtil.emptyIfNull(contract.getEntries()).stream().map(this::toEntryDto).toList());
        return dto;
    }

    public PurchaseOrderEntryDto toEntryDto(PurchaseOrderEntry entry) {
        var dto = modelMapper.map(entry, PurchaseOrderEntryDto.class);

        dto.setStyleId(entry.getStyle() != null ? entry.getStyle().getId() : null);
        dto.setStyle(Optional.ofNullable(entry.getStyle()).map(s -> modelMapper.map(s, StyleVo.class)).orElse(null));
        dto.setOrderId(Optional.ofNullable(entry.getPurchaseOrder()).map(DomainRoot::getId).orElse(null));
        dto.setTotalAmountWithTax(Optional.ofNullable(entry.getContractAmount()).map(ContractAmount::getTotalAmountWithTax).orElse(null));
        dto.setTotalAmount(Optional.ofNullable(entry.getContractAmount()).map(ContractAmount::getTotalAmount).orElse(null));
        dto.setTaxAmount(Optional.ofNullable(entry.getContractAmount()).map(ContractAmount::getTaxAmount).orElse(null));

        var conversionRate = entry.getMaterial() != null && entry.getMaterial().getConversionRate() != null
            ? entry.getMaterial().getConversionRate()
            : BigDecimal.ONE;
        dto.setEffectivePurchaseQty(entry.getPurchaseQty() != null
            ? entry.getPurchaseQty().multiply(conversionRate)
            : BigDecimal.ZERO);

        return dto;
    }


}
