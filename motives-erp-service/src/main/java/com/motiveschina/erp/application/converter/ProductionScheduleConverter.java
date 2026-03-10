package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.actions.ProductionScheduleAction;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.domain.customs.sas.SasNptsEmlHead;
import com.motiveschina.erp.domain.customs.sas.SasNptsEmlHeadRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductionScheduleConverter {

    private final ModelMapper modelMapper;
    private final ActionManager actionManager;
    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;

    public ProductionScheduleDto toDto(ProductionSchedule schedule) {
        if (schedule == null) return null;
        var dto = modelMapper.map(schedule, ProductionScheduleDto.class);
        dto.setAction(actionManager.getPermission(schedule, ProductionScheduleAction.class));
        if (schedule.getSasNptsEmlHeadId() != null) {
            sasNptsEmlHeadRepository.findById(schedule.getSasNptsEmlHeadId())
                .map(SasNptsEmlHead::getRcvgdEtpsNm)
                .ifPresent(dto::setSasNptsEmlHeadRcvgdEtpsNm);
        }
        return dto;
    }

}
