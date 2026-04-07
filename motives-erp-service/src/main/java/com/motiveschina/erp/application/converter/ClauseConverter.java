package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.ClauseDto;
import com.motiveschina.erp.domain.sys.clause.Clause;
import org.springframework.stereotype.Component;

@Component
public class ClauseConverter {

    public ClauseDto toDto(Clause clause) {
        if (clause == null) return null;
        return BeanUtil.copyProperties(clause, ClauseDto.class);
    }

}
