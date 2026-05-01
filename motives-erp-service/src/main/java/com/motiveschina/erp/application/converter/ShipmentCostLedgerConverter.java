package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostSummaryItemDto;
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
        BeanUtil.copyProperties(entity, dto);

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

        dto.setAmountRmbWithTax(entity.getAmountWithTax());
        dto.setAmountRmbWithoutTax(entity.getAmountWithoutTax());

        return dto;
    }

    /**
     * 实体转Summary DTO（简化转换）
     */
    public BulkShipmentCostSummaryItemDto toSummaryDto(ShipmentCostLedger entity) {
        if (entity == null) return null;

        var dto = new BulkShipmentCostSummaryItemDto();
        BeanUtil.copyProperties(entity, dto);

        dto.setShipmentId(Optional.ofNullable(entity.getShipment())
            .map(DomainRoot::getId)
            .orElse(null));

        return dto;
    }
}
