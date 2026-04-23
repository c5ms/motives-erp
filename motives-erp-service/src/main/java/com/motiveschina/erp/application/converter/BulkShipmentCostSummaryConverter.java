package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.model.dto.BulkShipmentCompanyCostDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostSummaryItemDto;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCompanyCost;
import com.motiveschina.erp.framework.core.DomainRoot;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class BulkShipmentCostSummaryConverter {

    public BulkShipmentCostSummaryItemDto toItemDto(BulkShipmentCompanyCost entity) {
        if (entity == null) return null;

        var dto = new BulkShipmentCostSummaryItemDto();
        BeanUtil.copyProperties(entity, dto);

        dto.setShipmentId(Optional.ofNullable(entity.getShipment())
            .map(DomainRoot::getId)
            .orElse(null));

        return dto;
    }

    public BulkShipmentCompanyCostDto toCompanyCostDto(BulkShipmentCompanyCost entity) {
        if (entity == null) return null;

        var dto = new BulkShipmentCompanyCostDto();
        BeanUtil.copyProperties(entity, dto);

        dto.setShipmentId(Optional.ofNullable(entity.getShipment())
            .map(DomainRoot::getId)
            .orElse(null));

        dto.setCompanyId(Optional.ofNullable(entity.getCompany())
            .map(DomainRoot::getId)
            .orElse(null));

        dto.setIsOverseas(entity.getIsOverseas());

        return dto;
    }
}