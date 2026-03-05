package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "角色查询条件")
public class RoleQuery {
    @Schema(description = "名称模糊")
    private String name;
}
