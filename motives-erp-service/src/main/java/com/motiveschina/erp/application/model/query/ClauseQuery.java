package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.clause.ClauseStatus;
import com.motiveschina.erp.domain.common.clause.ClauseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "条款查询条件")
public class ClauseQuery {

    @Schema(description = "名称")
    private String name;

    @Schema(description = "类型")
    private ClauseType type;

    @Schema(description = "状态")
    private ClauseStatus status;
}

