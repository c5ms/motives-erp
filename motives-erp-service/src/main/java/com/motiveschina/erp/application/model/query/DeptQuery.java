package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "部门查询")
public class DeptQuery {

    @Schema(description = "部门名称")
    private String name;

    @Schema(description = "是否启用")
    private Boolean active;
}