package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.FinancialCostReportItemDto;
import com.motiveschina.erp.application.model.dto.ShipmentCostLedgerDto;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedger;
import com.motiveschina.erp.framework.core.DomainRoot;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 成本账转换器
 * <p>
 * 负责：ShipmentCostLedger ↔ ShipmentCostLedgerDto 转换
 * </p>
 */
@Component
public class ShipmentCostLedgerConverter {

    /**
     * 实体转DTO（完整转换）
     */
    public ShipmentCostLedgerDto toDto(ShipmentCostLedger entity) {
        if (entity == null) return null;

        var dto = new ShipmentCostLedgerDto();

        dto.setId(entity.getId());

        dto.setOwnerType(entity.getOwnerType() != null ? entity.getOwnerType().name() : null);
        dto.setOwnerRegion(entity.getOwnerRegion() != null ? entity.getOwnerRegion().name() : null);

        dto.setCounterpartyType(entity.getCounterpartyType() != null ? entity.getCounterpartyType().name() : null);

        dto.setCostType(entity.getCostType());
        dto.setFeeType(entity.getFeeType());
        dto.setGoodType(entity.getGoodType());

        dto.setCurrency(entity.getAmount().getCurrency());
        dto.setAmount(entity.getAmount().getAmount());

        dto.setAmountUsd(entity.getAmountUsd());
        dto.setAmountRmbWithTax(entity.getAmountWithTax());
        dto.setAmountRmbWithoutTax(entity.getAmountWithoutTax());

        dto.setCostDate(entity.getCostDate() != null ? entity.getCostDate().toString() : null);

        dto.setShipmentId(Optional.ofNullable(entity.getShipment())
            .map(DomainRoot::getId)
            .orElse(null));

        dto.setOwnerCompanyId(Optional.ofNullable(entity.getOwnerCompany())
            .map(DomainRoot::getId)
            .orElse(null));

        dto.setOwnerFactoryId(Optional.ofNullable(entity.getOwnerFactory())
            .map(DomainRoot::getId)
            .orElse(null));

        dto.setCounterpartyCompanyId(Optional.ofNullable(entity.getCounterpartyCompany())
            .map(DomainRoot::getId)
            .orElse(null));

        dto.setCounterpartySupplierId(Optional.ofNullable(entity.getCounterpartySupplier())
            .map(DomainRoot::getId)
            .orElse(null));

        dto.setCounterpartyFactoryId(Optional.ofNullable(entity.getCounterpartyFactory())
            .map(DomainRoot::getId)
            .orElse(null));

        return dto;
    }
}
