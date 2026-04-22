package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.application.model.dto.MaterialLedgerDto;
import com.motiveschina.erp.application.model.dto.MaterialLedgerTransactionDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.ledger.MaterialLedger;
import com.motiveschina.erp.domain.ledger.MaterialLedgerDirection;
import com.motiveschina.erp.domain.ledger.MaterialLedgerTransaction;
import com.motiveschina.erp.framework.core.DomainRoot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialLedgerConverter {

    public MaterialLedgerDto toQueryResult(MaterialLedger entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, MaterialLedgerDto.class);

        dto.setMaterialId(Optional.ofNullable(entity.getMaterial()).map(DomainRoot::getId).orElse(null));
        dto.setSupplierId(Optional.ofNullable(entity.getSupplier()).map(DomainRoot::getId).orElse(null));
        dto.setFactoryId(Optional.ofNullable(entity.getFactory()).map(DomainRoot::getId).orElse(null));
        dto.setCustomerId(Optional.ofNullable(entity.getCustomer()).map(DomainRoot::getId).orElse(null));
        dto.setStyleId(Optional.ofNullable(entity.getStyle()).map(DomainRoot::getId).orElse(null));
        dto.setProductionScheduleId(Optional.ofNullable(entity.getProductionSchedule()).map(DomainRoot::getId).orElse(null));
        dto.setReceiptItemId(Optional.ofNullable(entity.getReceiptItem()).map(DomainRoot::getId).orElse(null));
        dto.setReceiptId(Optional.ofNullable(entity.getReceipt()).map(DomainRoot::getId).orElse(null));
        dto.setSettlementId(Optional.ofNullable(entity.getSettlement()).map(DomainRoot::getId).orElse(null));
        dto.setBulkOrderId(Optional.ofNullable(entity.getBulkOrder()).map(DomainRoot::getId).orElse(null));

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
        dto.setContract(Optional.ofNullable(entity.getContract())
            .map(c -> BeanUtil.copyProperties(c, MaterialPurchaseContractVo.class))
            .orElse(null));
        dto.setBuyerId(Optional.ofNullable(entity.getBuyer()).map(DomainRoot::getId).orElse(null));
        dto.setBuyer(Optional.ofNullable(entity.getBuyer())
            .map(b -> BeanUtil.copyProperties(b, CompanyVo.class))
            .orElse(null));
        dto.setIsOverseas(entity.getIsOverseas());

        dto.setBusinessDate(entity.getTransactions().stream()
            .filter(tx -> tx.getDirection() == MaterialLedgerDirection.IN)
            .findFirst()
            .map(MaterialLedgerTransaction::getBusinessDate)
            .orElse(null));

        dto.setContractUnitPrice(entity.getContractUnitPrice());
        dto.setSettledUnitPrice(entity.getSettledUnitPrice());
        dto.setInvoiceUnitPrice(entity.getInvoiceUnitPrice());
        dto.setCurrency(entity.getCurrency());

        if (Boolean.TRUE.equals(entity.getIsOverseas())) {
            var adjustedUnitPrice = entity.getAdjustedUnitPrice();
            if (adjustedUnitPrice == null && entity.getInAmount() != null && entity.getInQty() != null
                && NumberUtil.isGreater(entity.getInQty(), BigDecimal.ZERO)) {
                adjustedUnitPrice = entity.getInAmount().divide(entity.getInQty(), 4, RoundingMode.HALF_UP);
            }
            dto.setAdjustedUnitPrice(adjustedUnitPrice);

            if (adjustedUnitPrice != null && entity.getSettledUnitPrice() != null
                && NumberUtil.isGreater(entity.getSettledUnitPrice(), BigDecimal.ZERO)) {
                var markupRate = adjustedUnitPrice.subtract(entity.getSettledUnitPrice())
                    .divide(entity.getSettledUnitPrice(), 4, RoundingMode.HALF_UP);
                dto.setMarkupCoefficient(markupRate);
            }
        }

        dto.setInvoicedAmount(entity.getInvoicedAmount());
        dto.setUninvoicedAmount(NumberUtil.sub(entity.getInAmount(), entity.getInvoicedAmount()));
        dto.setInvoiceStatus(entity.getInvoiceStatus() != null ? entity.getInvoiceStatus().name() : null);
        dto.setInvoiceNos(entity.getInvoiceNos());

        return dto;
    }

    public MaterialLedgerDto toDto(MaterialLedger entity) {
        return toQueryResult(entity);
    }

    public MaterialLedgerTransactionDto toTransactionDto(MaterialLedgerTransaction entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, MaterialLedgerTransactionDto.class);

        dto.setLedgerId(Optional.ofNullable(entity.getLedger()).map(DomainRoot::getId).orElse(null));
        dto.setReceiptItemId(Optional.ofNullable(entity.getReceiptItem()).map(DomainRoot::getId).orElse(null));

        return dto;
    }
}
