package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.actions.ProductionScheduleAction;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ProductionContractVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionContractFee;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductionScheduleConverter {

    private final ModelMapper modelMapper;
    private final ProductionContractConverter productionContractConverter;
    private final ActionManager actionManager;

    public ProductionScheduleDto toDto(ProductionSchedule schedule) {
        if (schedule == null) return null;
        var dto = modelMapper.map(schedule, ProductionScheduleDto.class);
        dto.setAction(actionManager.getPermission(schedule, ProductionScheduleAction.class));
        return dto;
    }

}
