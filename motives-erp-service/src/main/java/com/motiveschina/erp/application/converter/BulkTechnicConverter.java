package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.BulkTechnicDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.bulk.technic.BulkTechnic;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class BulkTechnicConverter {

    public BulkTechnicDto toDto(BulkTechnic bulkTechnic) {
        if (bulkTechnic == null) return null;
        var dto = BeanUtil.copyProperties(bulkTechnic, BulkTechnicDto.class);
        dto.setCustomerId(bulkTechnic.getCustomer() != null ? bulkTechnic.getCustomer().getId() : null);
        dto.setCustomer(Optional.ofNullable(bulkTechnic.getCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setStyleId(bulkTechnic.getStyle() != null ? bulkTechnic.getStyle().getId() : null);
        dto.setStyle(Optional.ofNullable(bulkTechnic.getStyle()).map(s -> BeanUtil.copyProperties(s, StyleVo.class)).orElse(null));
        dto.setFileIds(bulkTechnic.getFiles());
        return dto;
    }

}
