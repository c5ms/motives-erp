package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.BulkBudgetDto;
import com.motiveschina.erp.application.model.dto.BulkBudgetItemDto;
import com.motiveschina.erp.application.model.dto.BulkBudgetMaterialDto;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.bulk.budget.BulkBudget;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetItem;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetMaterial;
import com.motiveschina.erp.framework.core.DomainRoot;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class BulkBudgetConverter {

    public BulkBudgetDto toQueryResult(BulkBudget budget) {
        if (budget == null) return null;
        var dto = BeanUtil.copyProperties(budget, BulkBudgetDto.class, BulkBudget.Fields.items, BulkBudget.Fields.materials);
        enrichIds(budget, dto);
        return dto;
    }

    public BulkBudgetDto toDto(BulkBudget budget) {
        if (budget == null) return null;
        var dto = toQueryResult(budget);
        enrichDetail(budget, dto);
        return dto;
    }

    public BulkBudgetMaterialDto toBulkBudgetMaterialDto(BulkBudgetMaterial material) {
        if (material == null) return null;
        var dto = BeanUtil.copyProperties(material, BulkBudgetMaterialDto.class);
        dto.setMaterialId(Optional.ofNullable(material.getMaterial()).map(DomainRoot::getId).orElse(null));
        dto.setMaterial(Optional.ofNullable(material.getMaterial()).map(m -> BeanUtil.copyProperties(m, MaterialVo.class)).orElse(null));
        return dto;
    }

    public BulkBudgetItemDto toDto(BulkBudgetItem item) {
        if (item == null) return null;
        var dto = BeanUtil.copyProperties(item, BulkBudgetItemDto.class);
        dto.setBudgetId(item.getBudget() != null ? item.getBudget().getId() : null);
        dto.setBulkOrderId(Optional.ofNullable(item.getBulkOrder()).map(DomainRoot::getId).orElse(null));
        dto.setBulkOrder(Optional.ofNullable(item.getBulkOrder()).map(this::toBulkOrderVo).orElse(null));
        return dto;
    }

    private void enrichIds(BulkBudget budget, BulkBudgetDto dto) {
        dto.setCustomerId(Optional.ofNullable(budget.getCustomer()).map(DomainRoot::getId).orElse(null));
    }

    private void enrichDetail(BulkBudget budget, BulkBudgetDto dto) {
        dto.setCustomer(Optional.ofNullable(budget.getCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setMaterials(CollectionUtils.emptyIfNull(budget.getMaterials()).stream().map(this::toBulkBudgetMaterialDto).toList());
        dto.setItems(CollectionUtils.emptyIfNull(budget.getItems()).stream().map(this::toDto).toList());
    }

    private BulkOrderVo toBulkOrderVo(com.motiveschina.erp.domain.bulk.order.BulkOrder order) {
        if (order == null) return null;
        var vo = BeanUtil.copyProperties(order, BulkOrderVo.class);
        vo.setItems(Optional.ofNullable(order.getItems()).map(list -> BeanUtil.copyToList(list, BulkOrderDto.BulkOrderItemDto.class)).orElse(null));
        return vo;
    }
}
