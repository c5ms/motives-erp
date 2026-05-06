package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.MaterialIntercompanyLedgerDto;
import com.motiveschina.erp.application.model.dto.MaterialIntercompanyLedgerTransactionDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.financial.material.MaterialIntercompanyLedger;
import com.motiveschina.erp.domain.financial.material.MaterialIntercompanyLedgerTransaction;
import com.motiveschina.erp.domain.financial.material.MaterialLedgerDirection;
import com.motiveschina.erp.framework.core.DomainRoot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialIntercompanyLedgerConverter {

    public MaterialIntercompanyLedgerDto toQueryResult(MaterialIntercompanyLedger entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, MaterialIntercompanyLedgerDto.class);

        dto.setMaterialId(Optional.ofNullable(entity.getMaterial()).map(DomainRoot::getId).orElse(null));
        dto.setSupplierId(Optional.ofNullable(entity.getSupplier()).map(DomainRoot::getId).orElse(null));
        dto.setFactoryId(Optional.ofNullable(entity.getFactory()).map(DomainRoot::getId).orElse(null));
        dto.setCustomerId(Optional.ofNullable(entity.getCustomer()).map(DomainRoot::getId).orElse(null));
        dto.setStyleId(Optional.ofNullable(entity.getStyle()).map(DomainRoot::getId).orElse(null));
        dto.setBulkOrderId(Optional.ofNullable(entity.getBulkOrder()).map(DomainRoot::getId).orElse(null));
        dto.setContractId(Optional.ofNullable(entity.getPurchaseOrder()).map(DomainRoot::getId).orElse(null));
        dto.setSellerId(Optional.ofNullable(entity.getSeller()).map(DomainRoot::getId).orElse(null));
        dto.setBuyerId(Optional.ofNullable(entity.getBuyer()).map(DomainRoot::getId).orElse(null));
        dto.setMaterialBatchId(Optional.ofNullable(entity.getMaterialBatch()).map(DomainRoot::getId).orElse(null));

        dto.setMaterial(Optional.ofNullable(entity.getMaterial())
            .map(m -> BeanUtil.copyProperties(m, MaterialVo.class))
            .orElse(null));
        dto.setSupplier(Optional.ofNullable(entity.getSupplier())
            .map(s -> BeanUtil.copyProperties(s, SupplierVo.class))
            .orElse(null));
        dto.setFactory(Optional.ofNullable(entity.getFactory())
            .map(f -> BeanUtil.copyProperties(f, FactoryVo.class))
            .orElse(null));
        dto.setCustomer(Optional.ofNullable(entity.getCustomer())
            .map(c -> BeanUtil.copyProperties(c, CustomerVo.class))
            .orElse(null));
        dto.setStyle(Optional.ofNullable(entity.getStyle())
            .map(s -> BeanUtil.copyProperties(s, StyleVo.class))
            .orElse(null));
        dto.setBulkOrder(Optional.ofNullable(entity.getBulkOrder())
            .map(b -> BeanUtil.copyProperties(b, BulkOrderVo.class))
            .orElse(null));
        dto.setContract(Optional.ofNullable(entity.getPurchaseOrder())
            .map(c -> BeanUtil.copyProperties(c, PurchaseOrderVo.class))
            .orElse(null));
        dto.setSeller(Optional.ofNullable(entity.getSeller())
            .map(c -> BeanUtil.copyProperties(c, CompanyVo.class))
            .orElse(null));
        dto.setBuyer(Optional.ofNullable(entity.getBuyer())
            .map(c -> BeanUtil.copyProperties(c, CompanyVo.class))
            .orElse(null));

        dto.setBusinessDate(entity.getTransactions().stream()
            .filter(tx -> tx.getDirection() == MaterialLedgerDirection.IN)
            .findFirst()
            .map(MaterialIntercompanyLedgerTransaction::getBusinessDate)
            .orElse(entity.getTransferDate()));

        dto.setTransactions(entity.getTransactions().stream()
            .map(this::toTransactionDto)
            .toList());

        return dto;
    }

    public MaterialIntercompanyLedgerDto toDto(MaterialIntercompanyLedger entity) {
        return toQueryResult(entity);
    }

    public MaterialIntercompanyLedgerTransactionDto toTransactionDto(MaterialIntercompanyLedgerTransaction entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, MaterialIntercompanyLedgerTransactionDto.class);
        dto.setLedgerId(Optional.ofNullable(entity.getLedger()).map(DomainRoot::getId).orElse(null));
        return dto;
    }
}
