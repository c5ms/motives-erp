package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.common.clause.ClauseType;
import lombok.Data;

@Data
public class ClauseVo {
    private Long id;
    private String name;
    private ClauseType type;
    private String content;
}
