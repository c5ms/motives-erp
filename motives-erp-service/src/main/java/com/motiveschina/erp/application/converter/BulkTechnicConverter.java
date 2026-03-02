package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkTechnicDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.bulk.technic.BulkTechnic;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BulkTechnicConverter {

    private final ModelMapper modelMapper;

    public BulkTechnicDto toDto(BulkTechnic bulkTechnic) {
        if (bulkTechnic == null) return null;
        return modelMapper.map(bulkTechnic, BulkTechnicDto.class)
            .setCustomerId(bulkTechnic.getCustomer() != null ? bulkTechnic.getCustomer().getId() : null)
            .setCustomer(Optional.ofNullable(bulkTechnic.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setStyleId(bulkTechnic.getStyle() != null ? bulkTechnic.getStyle().getId() : null)
            .setStyle(Optional.ofNullable(bulkTechnic.getStyle()).map(s -> modelMapper.map(s, StyleVo.class)).orElse(null))
            .setFileIds(bulkTechnic.getFiles());
    }

}
