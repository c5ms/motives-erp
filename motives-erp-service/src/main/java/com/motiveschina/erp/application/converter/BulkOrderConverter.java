package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.framework.core.permission.PermissionManager;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;


@Component
@RequiredArgsConstructor
public class BulkOrderConverter {

    private final PermissionManager permissionManager;
    private final ModelMapper modelMapper;

    public BulkOrderDto toQueryResult(BulkOrder bulkOrder) {
        if (bulkOrder == null) return null;
        var dto = BeanUtil.copyProperties(bulkOrder, BulkOrderDto.class, BulkOrder.Fields.items);
        dto.setPermission(permissionManager.getPermission(bulkOrder));
        this.enrichId(bulkOrder, dto);
        return dto;
    }

    public BulkOrderDto toDto(BulkOrder bulkOrder) {
        if (bulkOrder == null) return null;
        var dto = BeanUtil.copyProperties(bulkOrder, BulkOrderDto.class);
        dto.setPermission(permissionManager.getPermission(bulkOrder));
        this.enrichId(bulkOrder, dto);
        return dto;
    }

    public BulkOrderDto.BulkOrderItemDto toDto(BulkOrderItem item) {
        if (item == null) return null;
        return BeanUtil.copyProperties(item, BulkOrderDto.BulkOrderItemDto.class);
    }

    // 填充其他无法自动填充的字段
    private void enrichId(BulkOrder bulkOrder, BulkOrderDto dto) {
        dto.setCustomerId(bulkOrder.getCustomer() != null ? bulkOrder.getCustomer().getId() : null);
        dto.setBomId(bulkOrder.getBom() != null ? bulkOrder.getBom().getId() : null);
        dto.setTakingFactoryId(bulkOrder.getTakingFactory() != null ? bulkOrder.getTakingFactory().getId() : null);
        dto.setTakingFactory(Optional.ofNullable(bulkOrder.getTakingFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null));
        dto.setQuotationId(bulkOrder.getQuotation() != null ? bulkOrder.getQuotation().getId() : null);
        dto.setStyleId(bulkOrder.getStyle() != null ? bulkOrder.getStyle().getId() : null);
    }

}

