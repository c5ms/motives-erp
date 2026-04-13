package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostSummaryCompanyCostDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostSummaryDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostSummaryItemDto;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummary;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummaryCompanyCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummaryItem;
import com.motiveschina.erp.framework.core.DomainRoot;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class BulkShipmentCostSummaryConverter {

    public BulkShipmentCostSummaryDto toDto(BulkShipmentCostSummary entity) {
        if (entity == null) return null;

        var dto = new BulkShipmentCostSummaryDto();
        BeanUtil.copyProperties(entity, dto);

        dto.setShipmentCostId(Optional.ofNullable(entity.getShipmentCost())
            .map(DomainRoot::getId)
            .orElse(null));

        dto.setItems(CollectionUtil.emptyIfNull(entity.getItems())
            .stream()
            .map(this::toItemDto)
            .toList());

        return dto;
    }

    public BulkShipmentCostSummaryItemDto toItemDto(BulkShipmentCostSummaryItem entity) {
        if (entity == null) return null;

        var dto = new BulkShipmentCostSummaryItemDto();
        BeanUtil.copyProperties(entity, dto);

        dto.setShipmentId(Optional.ofNullable(entity.getShipment())
            .map(DomainRoot::getId)
            .orElse(null));

        dto.setCompanyCosts(CollectionUtil.emptyIfNull(entity.getCompanyCosts())
            .stream()
            .map(this::toCompanyCostDto)
            .toList());

        return dto;
    }

    public BulkShipmentCostSummaryCompanyCostDto toCompanyCostDto(BulkShipmentCostSummaryCompanyCost entity) {
        if (entity == null) return null;

        var dto = new BulkShipmentCostSummaryCompanyCostDto();
        BeanUtil.copyProperties(entity, dto);

        dto.setCompanyId(Optional.ofNullable(entity.getCompany())
            .map(DomainRoot::getId)
            .orElse(null));

        return dto;
    }
}