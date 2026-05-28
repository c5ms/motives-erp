package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "系统内组织架构查询")
public class SystemGroupQuery {

    @Schema(description = "组织架构名称")
    private String name;

    @Schema(description = "是否启用")
    private Boolean active;

    @Schema(description = "是否自动创建")
    private Boolean autoCreated;
}