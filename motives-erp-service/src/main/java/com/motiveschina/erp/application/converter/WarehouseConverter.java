package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.WarehouseDto;
import com.motiveschina.erp.domain.sys.warehouse.Warehouse;
import org.springframework.stereotype.Component;

@Component
public class WarehouseConverter {

    public WarehouseDto toDto(Warehouse warehouse) {
        if (warehouse == null) return null;
        return BeanUtil.copyProperties(warehouse, WarehouseDto.class);
    }
}
