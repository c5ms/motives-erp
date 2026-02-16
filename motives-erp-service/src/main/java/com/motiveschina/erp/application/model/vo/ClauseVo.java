package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.sys.clause.ClauseStatus;
import com.motiveschina.erp.domain.sys.clause.ClauseType;
import lombok.Data;

@Data
public class ClauseVo {
    private Long id;
    private String name;
    private ClauseType type;
    private String content;
    private ClauseStatus status;
}
