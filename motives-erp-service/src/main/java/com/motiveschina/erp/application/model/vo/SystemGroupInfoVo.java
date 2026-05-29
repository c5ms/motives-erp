package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "系统组织架构信息")
public class SystemGroupInfoVo {

    @Schema(description = "系统组织架构编号")
    private String code;

    @Schema(description = "系统组织架构名称")
    private String name;
}