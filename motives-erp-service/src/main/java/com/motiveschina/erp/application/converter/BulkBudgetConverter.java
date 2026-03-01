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
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class BulkBudgetConverter {

    private final ModelMapper modelMapper;

    public BulkBudgetConverter(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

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
        return BeanUtil.copyProperties(material, BulkBudgetMaterialDto.class);
    }

    public BulkBudgetItemDto toDto(BulkBudgetItem item) {
        if (item == null) return null;
        var dto = BeanUtil.copyProperties(item, BulkBudgetItemDto.class);
        dto.setBudgetId(item.getBudget() != null ? item.getBudget().getId() : null);
        dto.setBulkOrderId(Optional.ofNullable(item.getBulkOrder()).map(DomainRoot::getId).orElse(null));
        dto.setBulkOrder(Optional.ofNullable(item.getBulkOrder()).map((element) -> modelMapper.map(element, BulkOrderVo.class)).orElse(null));
        return dto;
    }

    private void enrichIds(BulkBudget budget, BulkBudgetDto dto) {
        dto.setCustomerId(Optional.ofNullable(budget.getCustomer()).map(DomainRoot::getId).orElse(null));
        dto.setStyleId(Optional.ofNullable(budget.getStyle()).map(DomainRoot::getId).orElse(null));
    }

    private void enrichDetail(BulkBudget budget, BulkBudgetDto dto) {
        dto.setCustomer(Optional.ofNullable(budget.getCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setStyle(Optional.ofNullable(budget.getStyle()).map(s -> BeanUtil.copyProperties(s, com.motiveschina.erp.application.model.vo.StyleVo.class)).orElse(null));
        dto.setMaterials(CollectionUtils.emptyIfNull(budget.getMaterials()).stream().map(this::toBulkBudgetMaterialDto).toList());
        dto.setItems(CollectionUtils.emptyIfNull(budget.getItems()).stream().map(this::toDto).toList());
    }

}
