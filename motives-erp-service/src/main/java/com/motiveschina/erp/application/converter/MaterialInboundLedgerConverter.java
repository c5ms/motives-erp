package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.application.model.dto.MaterialInboundLedgerDto;
import com.motiveschina.erp.application.model.dto.MaterialInboundLedgerTransactionDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.financial.material.MaterialInboundLedger;
import com.motiveschina.erp.domain.financial.material.MaterialInboundLedgerTransaction;
import com.motiveschina.erp.domain.financial.material.MaterialLedgerDirection;
import com.motiveschina.erp.framework.core.DomainRoot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialInboundLedgerConverter {

    public MaterialInboundLedgerDto toQueryResult(MaterialInboundLedger entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, MaterialInboundLedgerDto.class);

        dto.setMaterialId(Optional.ofNullable(entity.getMaterial()).map(DomainRoot::getId).orElse(null));
        dto.setSupplierId(Optional.ofNullable(entity.getSupplier()).map(DomainRoot::getId).orElse(null));
        dto.setFactoryId(Optional.ofNullable(entity.getFactory()).map(DomainRoot::getId).orElse(null));
        dto.setCustomerId(Optional.ofNullable(entity.getCustomer()).map(DomainRoot::getId).orElse(null));
        dto.setStyleId(Optional.ofNullable(entity.getStyle()).map(DomainRoot::getId).orElse(null));
        dto.setProductionScheduleId(Optional.ofNullable(entity.getProductionSchedule()).map(DomainRoot::getId).orElse(null));
        dto.setMaterialBatchId(Optional.ofNullable(entity.getMaterialBatch()).map(DomainRoot::getId).orElse(null));
        dto.setMaterialReceiptId(Optional.ofNullable(entity.getMaterialReceipt()).map(DomainRoot::getId).orElse(null));
        dto.setPurchaseSettlementId(Optional.ofNullable(entity.getPurchaseSettlement()).map(DomainRoot::getId).orElse(null));
        dto.setBulkOrderId(Optional.ofNullable(entity.getBulkOrder()).map(DomainRoot::getId).orElse(null));
        dto.setCompanyId(Optional.ofNullable(entity.getPurchaseOrder())
            .map(po -> po.getCompany())
            .map(DomainRoot::getId)
            .orElse(null));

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
        dto.setProductionSchedule(Optional.ofNullable(entity.getProductionSchedule())
            .map(p -> BeanUtil.copyProperties(p, ProductionScheduleVo.class))
            .orElse(null));
        dto.setBulkOrder(Optional.ofNullable(entity.getBulkOrder())
            .map(b -> BeanUtil.copyProperties(b, BulkOrderVo.class))
            .orElse(null));
        dto.setPurchaseOrder(Optional.ofNullable(entity.getPurchaseOrder())
            .map(c -> BeanUtil.copyProperties(c, PurchaseOrderVo.class))
            .orElse(null));
        dto.setCompany(Optional.ofNullable(entity.getPurchaseOrder())
            .map(po -> po.getCompany())
            .map(c -> BeanUtil.copyProperties(c, CompanyVo.class))
            .orElse(null));

        dto.setBusinessDate(entity.getTransactions().stream()
            .filter(tx -> tx.getDirection() == MaterialLedgerDirection.IN)
            .findFirst()
            .map(MaterialInboundLedgerTransaction::getBusinessDate)
            .orElse(null));

        dto.setSettledUnitPrice(entity.getSettledUnitPrice());
        dto.setInvoiceUnitPrice(entity.getInvoiceUnitPrice());
        dto.setCurrency(entity.getCurrency());

        dto.setInvoicedAmount(entity.getInvoicedAmount());
        dto.setUninvoicedAmount(NumberUtil.sub(entity.getInAmount(), entity.getInvoicedAmount()));
        dto.setInvoiceStatus(entity.getInvoiceStatus() != null ? entity.getInvoiceStatus().name() : null);
        dto.setInvoiceNos(entity.getInvoiceNos());

        return dto;
    }

    public MaterialInboundLedgerDto toDto(MaterialInboundLedger entity) {
        return toQueryResult(entity);
    }

    public MaterialInboundLedgerTransactionDto toTransactionDto(MaterialInboundLedgerTransaction entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, MaterialInboundLedgerTransactionDto.class);

        dto.setLedgerId(Optional.ofNullable(entity.getLedger()).map(DomainRoot::getId).orElse(null));
        dto.setMaterialBatchId(Optional.ofNullable(entity.getMaterialBatch()).map(DomainRoot::getId).orElse(null));

        return dto;
    }
}
