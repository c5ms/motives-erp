package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "系统内组织架构简单信息")
public class SystemGroupVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "组织架构编号")
    private String code;

    @Schema(description = "组织架构名称")
    private String name;

    @Schema(description = "是否启用")
    private Boolean active;
}